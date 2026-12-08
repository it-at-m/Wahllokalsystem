package de.muenchen.oss.wahllokalsystem.authservice.service;

import de.muenchen.oss.wahllokalsystem.authservice.domain.Authority;
import de.muenchen.oss.wahllokalsystem.authservice.domain.AuthorityRepository;
import de.muenchen.oss.wahllokalsystem.authservice.domain.LoginAttempt;
import de.muenchen.oss.wahllokalsystem.authservice.domain.LoginAttemptRepository;
import de.muenchen.oss.wahllokalsystem.authservice.domain.User;
import de.muenchen.oss.wahllokalsystem.authservice.domain.UserRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpServerErrorException;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

  @Value("${service.config.user.csv.eol}")
  String EOL = "\r\n";

  @Value("${service.config.user.authority.systemadmin}")
  @Getter
  String systemAdminAuthorityName = "ROLE_ADMIN_ADMIN";

  @Value("${service.config.user.authority.schriftfuehrung}")
  @Getter
  String schriftfuehrungAuthorityName = "WLS_WAHLVORSTAND";

  @Value("${service.config.user.authority.admin}")
  @Getter
  String adminAuthorityName = "MONITORING_HELPDESK";

  @Value("${service.config.user.authority.erfassungsteam}")
  @Getter
  String erfassungsteamAuthorityName = "ERFASSUNGSTEAM";

  @Value("${service.config.user.anzahlPinBloecke}")
  int anzahlPinBloecke;

  @Value("${service.config.user.prefixChars}")
  String prefixChars;

  @Value("${service.config.user.countCharsPrefix}")
  int countCharsPrefix;

  @Value("${service.config.user.countNumbersPin}")
  int countNumbersPin;

  @Value("${service.config.user.sizeOfTeam:5}")
  int sizeOfTeam;

  private static final int MAX_SIZE_OF_TEAM = 26;
  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  private final UserRepository userRepository;

  private final AuthorityRepository authorityRepository;

  private final LoginAttemptRepository loginAttemptRepository;

  private final LoginAttemptModelMapper loginAttemptModelMapper;

  private final UserModelMapper userModelMapper;

  @Value("${service.config.maxLoginAttempts}")
  @Getter
  @Setter
  private int maxLoginAttempts;

  @Transactional
  public void updateFailAttempts(final String username) {
    log.debug("updateFailAttempts({})", username);

    val user =
        userRepository
            .findByUsername(username)
            .orElseThrow(
                () -> {
                  log.warn("No user found for given username. Skipping updateFailAttempts.");
                  return new IllegalArgumentException(
                      "User with username " + username + " not found.");
                });

    val foundUserLoginAttempt = loginAttemptRepository.findByUsername(username);
    if (foundUserLoginAttempt.isEmpty()) {
      val newUserLoginAttempt = new LoginAttempt();
      newUserLoginAttempt.setUsername(username);
      newUserLoginAttempt.setAttempts(1);
      loginAttemptRepository.save(newUserLoginAttempt);
    } else {
      val existingLoginAttempt = foundUserLoginAttempt.get();
      int currentAttempts = existingLoginAttempt.getAttempts();
      existingLoginAttempt.setAttempts(currentAttempts + 1);
      existingLoginAttempt.setLastModified(LocalDateTime.now());
      loginAttemptRepository.save(existingLoginAttempt);
      // Wenn die Grenze überschritten ist den Benutzer sperren
      if (existingLoginAttempt.getAttempts() + 1 > maxLoginAttempts) {
        user.setAccountNonLocked(false);
        userRepository.save(user);
      }
    }
  }

  @Transactional
  public void resetFailAttempts(String username) {
    log.debug("resetFailAttempts({})", username);

    val user =
        userRepository
            .findByUsername(username)
            .orElseThrow(
                () -> {
                  log.warn("No user found for given username.");
                  return new IllegalArgumentException(
                      "User with username " + username + " not found.");
                });

    val foundUserLoginAttempt = loginAttemptRepository.findByUsername(username);
    if (foundUserLoginAttempt.isPresent()) {
      log.debug("Execute reset LoginAttempts for user!");
      user.setAccountNonLocked(true);
      userRepository.save(user);
      val loginAttempEntity = foundUserLoginAttempt.get();
      loginAttempEntity.setAttempts(0);
      loginAttempEntity.setLastModified(null);
      loginAttemptRepository.save(loginAttempEntity);
    }
  }

  public Optional<LoginAttemptModel> getUserAttempts(String username) {
    log.debug("getUserAttempts({})", username);

    if (!userRepository.exists(username)) {
      log.warn("No user found for given username.");
      throw new IllegalArgumentException("User with username " + username + " not found.");
    }

    return loginAttemptRepository.findByUsername(username).map(loginAttemptModelMapper::toModel);
  }

  public boolean doesUserExist(final String username) {
    return userRepository.findByUsername(username).isPresent();
  }

  public boolean isLocked(final String username) {
    val user = userRepository.findByUsername(username);
    return user.filter(value -> !value.isAccountNonLocked()).isPresent();
  }

  @Transactional
  @PreAuthorize("hasAuthority('ROLE_ADMIN_ADMIN')")
  public void deleteWahllokalBenutzer(String wahltagid) {
    userRepository.deleteUsersByWahltagID(wahltagid);
  }

  @Transactional
  @PreAuthorize("hasAuthority('ROLE_ADMIN_ADMIN')")
  public String exportWahllokalBenutzer(String wahltagID) {
    return usersToCSVString(userRepository.findByWahltagID(wahltagID));
  }

  @Transactional
  @PreAuthorize("hasAuthority('ROLE_ADMIN_ADMIN')")
  public String generateWahllokalBenutzer(UsersOfWahltagModel usersOfWahltag) {
    if (sizeOfTeam < 1) {
      throw new HttpServerErrorException(
          HttpStatus.INTERNAL_SERVER_ERROR,
          "Die Anzahl der Benutzer im Erfassungsteam muss größer oder gleich 1 sein.");
    }

    int effectiveSizeOfTeam = Math.min(sizeOfTeam, MAX_SIZE_OF_TEAM);

    if (sizeOfTeam > MAX_SIZE_OF_TEAM) {
      log.warn(
          "Die Anzahl der Benutzer für das Erfassungsteam ({}) ist größer "
              + MAX_SIZE_OF_TEAM
              + ". Es werden jedoch nur "
              + MAX_SIZE_OF_TEAM
              + " Benutzer erzeugt.",
          sizeOfTeam);
    }

    val startSuffix = 'A';

    deleteWahllokalBenutzer(usersOfWahltag.wahltagID());

    val newSchriftfuehrungAuthorities = Set.of(getAuthority(schriftfuehrungAuthorityName));
    val newSchriftfuehrungUsers =
        usersOfWahltag.users().stream()
            .map(
                user ->
                    userModelMapper.toUser(
                        usersOfWahltag.wahltagID(),
                        user,
                        newSchriftfuehrungAuthorities,
                        generatePin(),
                        generateName(user.wahlbezirknummer(), startSuffix),
                        "" + startSuffix))
            .toList();
    val persistedSchriftfuehrer = userRepository.saveAll(newSchriftfuehrungUsers);

    val newErfassungUserAuthorities = Set.of(getAuthority(erfassungsteamAuthorityName));

    List<User> newErfassungUsers = new ArrayList<>();

    for (val user : usersOfWahltag.users()) {
      for (int i = 1; i < effectiveSizeOfTeam; i++) {
        val suffixChar = (char) (startSuffix + i);
        newErfassungUsers.add(
            userModelMapper.toUser(
                usersOfWahltag.wahltagID(),
                user,
                newErfassungUserAuthorities,
                generatePin(),
                generateName(user.wahlbezirknummer(), suffixChar),
                "" + suffixChar));
      }
    }

    val persistedErfassungUsers = userRepository.saveAll(newErfassungUsers);

    return usersToCSVString(
        Stream.concat(
                StreamSupport.stream(persistedSchriftfuehrer.spliterator(), false),
                StreamSupport.stream(persistedErfassungUsers.spliterator(), false))
            .toList());
  }

  @Transactional
  public Optional<UserModel> getUser(String name) {
    val user = userRepository.findByUsername(name);
    return user.map(userModelMapper::toModel);
  }

  @Transactional
  public UserDetails getUserDetails(final String username) throws UsernameNotFoundException {
    val user =
        userRepository
            .findByUsername(username)
            .orElseThrow(
                () -> new UsernameNotFoundException(String.format("User %S not found!", username)));
    return userModelMapper.toSpringSecurityUser(user);
  }

  private String generatePin() {
    val pinBuilder = new StringBuilder();
    for (int i = 0; i < anzahlPinBloecke; i++) {
      if (i != 0) pinBuilder.append('-');
      pinBuilder.append(randomCharacters(countNumbersPin, "0123456789"));
    }
    return pinBuilder.toString();
  }

  private String generateName(final String wahlbezirkNummer, final char teamChar) {
    val randomPrefix = randomCharacters(countCharsPrefix, prefixChars).toLowerCase();
    return randomPrefix + teamChar + "-" + wahlbezirkNummer;
  }

  private String randomCharacters(int count, String characters) {
    if (count < 0 || (count > 0 && (characters == null || characters.isEmpty()))) {
      throw new IllegalArgumentException("Invalid random character configuration");
    }
    val result = new StringBuilder(count);
    for (int i = 0; i < count; i++) {
      result.append(characters.charAt(SECURE_RANDOM.nextInt(characters.length())));
    }
    return result.toString();
  }

  private String usersToCSVString(Iterable<User> users) {
    return StreamSupport.stream(users.spliterator(), false)
        .map(User::getUsername)
        .reduce((s, s2) -> s + EOL + s2)
        .orElse("Keine Nutzer zum angegebenen Wahltag gefunden.");
  }

  private Authority getAuthority(String authorityName) {
    return authorityRepository
        .findByAuthority(authorityName)
        .orElseThrow(
            () ->
                new HttpServerErrorException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Keine Authority <"
                        + authorityName
                        + "> gefunden, kann keine Benutzer anlegen"));
  }
}
