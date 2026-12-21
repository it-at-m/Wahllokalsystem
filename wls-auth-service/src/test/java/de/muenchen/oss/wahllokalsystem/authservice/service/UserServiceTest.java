package de.muenchen.oss.wahllokalsystem.authservice.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import de.muenchen.oss.wahllokalsystem.authservice.domain.Authority;
import de.muenchen.oss.wahllokalsystem.authservice.domain.AuthorityRepository;
import de.muenchen.oss.wahllokalsystem.authservice.domain.LoginAttempt;
import de.muenchen.oss.wahllokalsystem.authservice.domain.LoginAttemptRepository;
import de.muenchen.oss.wahllokalsystem.authservice.domain.User;
import de.muenchen.oss.wahllokalsystem.authservice.domain.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.client.HttpServerErrorException;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock UserRepository userRepository;

  @Mock AuthorityRepository authorityRepository;

  @Mock LoginAttemptRepository loginAttemptRepository;

  @Mock LoginAttemptModelMapper loginAttemptModelMapper;

  @Mock UserModelMapper userModelMapper;

  @InjectMocks UserService unitUnderTest;

  @Captor ArgumentCaptor<LoginAttempt> loginAttemptCaptor;

  @Captor ArgumentCaptor<User> userCaptor;

  @Nested
  class UpdateFailAttempts {

    @Test
    void should_throwExceptionWithUsername_when_userWithUsernameDoesNotExist() {
      val username = "username";

      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

      Assertions.assertThatThrownBy(() -> unitUnderTest.updateFailAttempts(username))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining(username);
    }

    @Test
    void should_createNewLoginAttemptInRepo_when_userWithUsernameExistsButHasNoLoginAttempt() {
      val username = "username";

      val mockedUserFromRepo = new User();

      Mockito.when(userRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedUserFromRepo));
      Mockito.when(loginAttemptRepository.findByUsername(username)).thenReturn(Optional.empty());

      unitUnderTest.updateFailAttempts(username);

      Mockito.verify(loginAttemptRepository).save(loginAttemptCaptor.capture());

      val expectedLoginAttempt = new LoginAttempt(username, 1, null);
      Assertions.assertThat(loginAttemptCaptor.getValue())
          .usingRecursiveComparison()
          .isEqualTo(expectedLoginAttempt);
    }

    @Test
    void should_updateExistingLoginAttemptInRepo_when_userWithUsernameExistsWithLoginAttempt() {
      val username = "username";

      val mockedUserFromRepo = new User();
      val mockedLoginAttemptFromRepo = new LoginAttempt(username, 1, null);

      Mockito.when(userRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedUserFromRepo));
      Mockito.when(loginAttemptRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedLoginAttemptFromRepo));

      unitUnderTest.updateFailAttempts(username);

      Mockito.verify(loginAttemptRepository).save(loginAttemptCaptor.capture());

      val expectedLoginAttempt = new LoginAttempt(username, 2, null);
      Assertions.assertThat(loginAttemptCaptor.getValue())
          .usingRecursiveComparison()
          .ignoringFields("lastModified")
          .isEqualTo(expectedLoginAttempt);
      Assertions.assertThat(loginAttemptCaptor.getValue().getLastModified()).isNotNull();
    }

    @Test
    void should_updateUserAsLocked_when_existingLoginAttemptsReachesMaxLoginAttempts() {
      val username = "username";
      unitUnderTest.setMaxLoginAttempts(3);

      val mockedUserFromRepo = new User();
      val mockedLoginAttemptFromRepo = new LoginAttempt();
      mockedLoginAttemptFromRepo.setAttempts(2);

      Mockito.when(userRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedUserFromRepo));
      Mockito.when(loginAttemptRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedLoginAttemptFromRepo));

      unitUnderTest.updateFailAttempts(username);

      Mockito.verify(userRepository).save(userCaptor.capture());

      Assertions.assertThat(userCaptor.getValue().isAccountNonLocked()).isFalse();
    }

    @Test
    void should_notUpdateUserAsLocked_when_existingLoginAttemptsNotReachesMaxLoginAttempts() {
      val username = "username";
      unitUnderTest.setMaxLoginAttempts(4);

      val mockedUserFromRepo = new User();
      val mockedLoginAttemptFromRepo = new LoginAttempt();
      mockedLoginAttemptFromRepo.setAttempts(2);

      Mockito.when(userRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedUserFromRepo));
      Mockito.when(loginAttemptRepository.findByUsername(username)).thenReturn(Optional.empty());

      unitUnderTest.updateFailAttempts(username);

      Mockito.verifyNoMoreInteractions(userRepository);
    }
  }

  @Nested
  class ResetFailAttempts {

    @Test
    void should_throwExceptionWithUsername_when_userWithUsernameDoesNotExist() {
      val username = "username";

      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

      Assertions.assertThatThrownBy(() -> unitUnderTest.resetFailAttempts(username))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining(username);
    }

    @Test
    void should_updateExistingLoginAttemptInRepo_when_userWithUsernameExistsWithLoginAttempt() {
      val username = "username";

      val mockedUserFromRepo = createUserWithNonLocked(false);
      val mockedLoginAttemptFromRepo = new LoginAttempt();
      mockedLoginAttemptFromRepo.setLastModified(LocalDateTime.now());
      mockedLoginAttemptFromRepo.setAttempts(10);

      Mockito.when(userRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedUserFromRepo));
      Mockito.when(loginAttemptRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedLoginAttemptFromRepo));

      unitUnderTest.resetFailAttempts(username);

      Mockito.verify(loginAttemptRepository).save(loginAttemptCaptor.capture());
      Assertions.assertThat(loginAttemptCaptor.getValue().getLastModified()).isNull();
      Assertions.assertThat(loginAttemptCaptor.getValue().getAttempts()).isEqualTo(0);
    }

    @Test
    void should_unlockUser_when_userWithUsernameDoesExist() {
      val username = "username";

      val mockedUserFromRepo = createUserWithNonLocked(false);
      val mockedLoginAttemptFromRepo = new LoginAttempt();

      Mockito.when(userRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedUserFromRepo));
      Mockito.when(loginAttemptRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedLoginAttemptFromRepo));

      unitUnderTest.resetFailAttempts(username);

      Mockito.verify(userRepository).save(userCaptor.capture());
      Assertions.assertThat(userCaptor.getValue().isAccountNonLocked()).isTrue();
    }
  }

  @Nested
  class GetUserAttempts {

    @Test
    void should_returnLoginAttemptModel_when_userAndAttemptExistsForThatUsername() {
      val username = "username";

      val mockedLoginAttemptFromRepo = new LoginAttempt();
      val mockedLoginAttemptAsModel = createLoginAttemptModel();

      Mockito.when(userRepository.exists(username)).thenReturn(true);
      Mockito.when(loginAttemptRepository.findByUsername(username))
          .thenReturn(Optional.of(mockedLoginAttemptFromRepo));
      Mockito.when(loginAttemptModelMapper.toModel(mockedLoginAttemptFromRepo))
          .thenReturn(mockedLoginAttemptAsModel);

      val result = unitUnderTest.getUserAttempts(username);

      Assertions.assertThat(result.get()).isEqualTo(mockedLoginAttemptAsModel);
    }

    @Test
    void should_throwExceptionWithUsername_when_userWithThatUsernameDoesNotExist() {
      val username = "username";

      Mockito.when(userRepository.exists(username)).thenReturn(false);

      Assertions.assertThatThrownBy(() -> unitUnderTest.getUserAttempts(username))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining(username);
    }

    @Test
    void should_returnEmptyOptional_when_userUserExistsButHasNoLoginAttempt() {
      val username = "username";

      Mockito.when(userRepository.exists(username)).thenReturn(true);
      Mockito.when(loginAttemptRepository.findByUsername(username)).thenReturn(Optional.empty());

      val result = unitUnderTest.getUserAttempts(username);

      Assertions.assertThat(result).isEmpty();
    }
  }

  @Nested
  class DoesUserExist {

    @Test
    void should_returnTrue_when_userExists() {
      val username = "username";

      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(new User()));

      Assertions.assertThat(unitUnderTest.doesUserExist(username)).isTrue();
    }

    @Test
    void should_returnFalse_when_userDoesNotExist() {
      val username = "username";

      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

      Assertions.assertThat(unitUnderTest.doesUserExist(username)).isFalse();
    }
  }

  @Nested
  class IsLocked {

    @Test
    void should_returnTrue_when_userNonLockedIsFalse() {
      val username = "username";

      val mockedRepoUser = createUserWithNonLocked(false);
      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockedRepoUser));

      val result = unitUnderTest.isLocked(username);

      Assertions.assertThat(result).isTrue();
    }

    @Test
    void should_returnFalse_when_userDoesNotExist() {
      val username = "username";

      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

      val result = unitUnderTest.isLocked(username);

      Assertions.assertThat(result).isFalse();
    }

    @Test
    void should_returnFalse_when_userNonLockedIsTrue() {
      val username = "username";

      val mockedRepoUser = createUserWithNonLocked(true);
      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockedRepoUser));

      val result = unitUnderTest.isLocked(username);

      Assertions.assertThat(result).isFalse();
    }
  }

  @Nested
  class GetUser {

    @Test
    void should_returnUserModel_when_userExistsForGivenUsername() {
      val username = "Hansi";
      val mockedUser = new User();
      val mockedUserModel = createUserModel();

      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockedUser));
      Mockito.when(userModelMapper.toModel(mockedUser)).thenReturn(mockedUserModel);

      val result = unitUnderTest.getUser(username);

      Assertions.assertThat(result.get()).isEqualTo(mockedUserModel);
    }
  }

  @Nested
  class DeleteWahllokalBenutzer {

    @Test
    void should_callRepoWithWahltagID_when_wahltagIDIsGiven() {
      val wahltagID = "wahltagID";

      unitUnderTest.deleteWahllokalBenutzer(wahltagID);

      Mockito.verify(userRepository).deleteUsersByWahltagID(wahltagID);
    }
  }

  @Nested
  class ExportWahllokalBenutzer {

    @Test
    void should_returnListWithUsers_when_usersForWahltagIDExists() {
      val wahltagID = "wahltagID";

      unitUnderTest.EOL = ";";

      val mockedRepoUsers =
          List.of(
              createUserWithUsername("user1"),
              createUserWithUsername("user2"),
              createUserWithUsername("user3"));
      Mockito.when(userRepository.findByWahltagID(wahltagID)).thenReturn(mockedRepoUsers);

      val result = unitUnderTest.exportWahllokalBenutzer(wahltagID);

      val expectedResult = "user1;user2;user3";
      Assertions.assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void should_returnDefaultString_when_noUsersForWahltagIDExists() {
      val wahltagID = "wahltagID";

      Mockito.when(userRepository.findByWahltagID(wahltagID)).thenReturn(Collections.emptyList());

      val result = unitUnderTest.exportWahllokalBenutzer(wahltagID);

      val expectedResult = "Keine Nutzer zum angegebenen Wahltag gefunden.";
      Assertions.assertThat(result).isEqualTo(expectedResult);
    }
  }

  @Nested
  class GenerateWahllokalBenutzer {

    @Test
    void should_throwException_when_authorityToLinkToUserDoesNotExist() {
      unitUnderTest.sizeOfTeam = 5;

      val wahltagID = "wahltagID";
      val user1 =
          new WahllokalUserInfoModel(
              "101",
              LocalDate.now(),
              "wbzID1",
              WahlbezirksartModel.UWB,
              List.of(new WbidWahlnummerModel("wbzID1", "1", "wahlID1")));
      val usersOfWahltag = new UsersOfWahltagModel(wahltagID, List.of(user1));

      unitUnderTest.schriftfuehrungAuthorityName = "WahlvorstandAuthorityName";

      Mockito.when(authorityRepository.findByAuthority("WahlvorstandAuthorityName"))
          .thenReturn(Optional.empty());

      val expectedException =
          new HttpServerErrorException(
              HttpStatus.INTERNAL_SERVER_ERROR,
              "Keine Authority <WahlvorstandAuthorityName> gefunden, kann keine Benutzer anlegen");
      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.generateWahllokalBenutzer(usersOfWahltag))
          .usingRecursiveComparison()
          .isEqualTo(expectedException);
    }

    @Test
    void should_throwException_when_sizeOfTeamIsLowerThan1() {
      unitUnderTest.sizeOfTeam = 0;

      val wahltagID = "wahltagID";
      val user1 =
          new WahllokalUserInfoModel(
              "101",
              LocalDate.now(),
              "wbzID1",
              WahlbezirksartModel.UWB,
              List.of(new WbidWahlnummerModel("wbzID1", "1", "wahlID1")));
      val usersOfWahltag = new UsersOfWahltagModel(wahltagID, List.of(user1));

      val expectedException =
          new HttpServerErrorException(
              HttpStatus.INTERNAL_SERVER_ERROR,
              "Die Anzahl der Benutzer im Erfassungsteam muss größer oder gleich 1 sein.");
      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.generateWahllokalBenutzer(usersOfWahltag))
          .usingRecursiveComparison()
          .isEqualTo(expectedException);
    }

    @Test
    void should_deleteUsersOfWahltag_when_wahltagIDIsGiven() {
      unitUnderTest.sizeOfTeam = 5;

      val wahltagID = "wahltagID";
      val user1 =
          new WahllokalUserInfoModel(
              "101",
              LocalDate.now(),
              "wbzID1",
              WahlbezirksartModel.UWB,
              List.of(new WbidWahlnummerModel("wbzID1", "1", "wahlID1")));
      val usersOfWahltag = new UsersOfWahltagModel(wahltagID, List.of(user1));

      unitUnderTest.schriftfuehrungAuthorityName = "WahlvorstandAuthorityName";
      unitUnderTest.erfassungsteamAuthorityName = "ErfassungAuthorityName";

      val mockedAuthority = new Authority();
      Mockito.when(authorityRepository.findByAuthority("WahlvorstandAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));
      Mockito.when(authorityRepository.findByAuthority("ErfassungAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));

      unitUnderTest.generateWahllokalBenutzer(usersOfWahltag);

      Mockito.verify(userRepository).deleteUsersByWahltagID(wahltagID);
    }

    @Test
    void should_returnStringWithCreatedUsers_when_wahltagIDIsGiven() {
      unitUnderTest.sizeOfTeam = 5;

      val wahltagID = "wahltagID";
      val user1 =
          new WahllokalUserInfoModel(
              "101",
              LocalDate.now(),
              "wbzID1",
              WahlbezirksartModel.UWB,
              List.of(new WbidWahlnummerModel("wbzID1", "1", "wahlID1")));
      val user2 =
          new WahllokalUserInfoModel(
              "102",
              LocalDate.now(),
              "wbzID2",
              WahlbezirksartModel.UWB,
              List.of(new WbidWahlnummerModel("wbzID2", "2", "wahlID2")));
      val usersOfWahltag = new UsersOfWahltagModel(wahltagID, List.of(user1, user2));

      unitUnderTest.schriftfuehrungAuthorityName = "WahlvorstandAuthorityName";
      unitUnderTest.erfassungsteamAuthorityName = "ErfassungAuthorityName";
      unitUnderTest.EOL = ";";

      val mockedAuthority = new Authority();
      val mockedPersistedUsers =
          List.of(createUserWithUsername("user1"), createUserWithUsername("user2"));

      Mockito.when(authorityRepository.findByAuthority("WahlvorstandAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));
      Mockito.when(authorityRepository.findByAuthority("ErfassungAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));
      Mockito.when(userRepository.saveAll(any())).thenReturn(mockedPersistedUsers);

      val result = unitUnderTest.generateWahllokalBenutzer(usersOfWahltag);

      val expectedResult = "user1;user2;user1;user2";
      Assertions.assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void should_create26User_when_sizeOfTeamIsGreaterThan26() {
      unitUnderTest.sizeOfTeam = 27;

      unitUnderTest.schriftfuehrungAuthorityName = "WahlvorstandAuthorityName";
      unitUnderTest.erfassungsteamAuthorityName = "ErfassungAuthorityName";

      val wahltagID = "wahltagID";
      val user1 =
          new WahllokalUserInfoModel(
              "101",
              LocalDate.now(),
              "wbzID1",
              WahlbezirksartModel.UWB,
              List.of(new WbidWahlnummerModel("wbzID1", "1", "wahlID1")));
      val usersOfWahltag = new UsersOfWahltagModel(wahltagID, List.of(user1));

      val mockedAuthority = new Authority();
      Mockito.when(authorityRepository.findByAuthority("WahlvorstandAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));
      Mockito.when(authorityRepository.findByAuthority("ErfassungAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));

      unitUnderTest.generateWahllokalBenutzer(usersOfWahltag);

      Mockito.verify(userModelMapper, Mockito.times(26))
          .toUser(eq(wahltagID), eq(user1), any(), any(), any(), any());
    }

    @Test
    void should_createPin_when_creatingUserEntity() {
      unitUnderTest.sizeOfTeam = 5;

      unitUnderTest.schriftfuehrungAuthorityName = "WahlvorstandAuthorityName";
      unitUnderTest.erfassungsteamAuthorityName = "ErfassungAuthorityName";
      unitUnderTest.countNumbersPin = 4;
      unitUnderTest.anzahlPinBloecke = 3;

      val wahltagID = "wahltagID";
      val user1 =
          new WahllokalUserInfoModel(
              "101",
              LocalDate.now(),
              "wbzID1",
              WahlbezirksartModel.UWB,
              List.of(new WbidWahlnummerModel("wbzID1", "1", "wahlID1")));
      val usersOfWahltag = new UsersOfWahltagModel(wahltagID, List.of(user1));

      val mockedAuthority = new Authority();
      Mockito.when(authorityRepository.findByAuthority("WahlvorstandAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));
      Mockito.when(authorityRepository.findByAuthority("ErfassungAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));

      unitUnderTest.generateWahllokalBenutzer(usersOfWahltag);

      val pinCaptor = ArgumentCaptor.forClass(String.class);
      Mockito.verify(userModelMapper, Mockito.times(5))
          .toUser(eq(wahltagID), eq(user1), any(), pinCaptor.capture(), any(), any());

      Assertions.assertThat(pinCaptor.getAllValues())
          .allMatch(pin -> pin.matches("\\d\\d\\d\\d-\\d\\d\\d\\d-\\d\\d\\d\\d"));
    }

    @Test
    void should_createUsername_when_creatingUserEntity() {
      unitUnderTest.sizeOfTeam = 5;

      unitUnderTest.schriftfuehrungAuthorityName = "WahlvorstandAuthorityName";
      unitUnderTest.erfassungsteamAuthorityName = "ErfassungAuthorityName";
      unitUnderTest.prefixChars = "0123456789";
      unitUnderTest.countCharsPrefix = 6;

      val wahltagID = "wahltagID";
      val user1 =
          new WahllokalUserInfoModel(
              "101",
              LocalDate.now(),
              "wbzID1",
              WahlbezirksartModel.UWB,
              List.of(new WbidWahlnummerModel("wbzID1", "1", "wahlID1")));
      val usersOfWahltag = new UsersOfWahltagModel(wahltagID, List.of(user1));

      val mockedAuthority = new Authority();
      Mockito.when(authorityRepository.findByAuthority("WahlvorstandAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));

      Mockito.when(authorityRepository.findByAuthority("ErfassungAuthorityName"))
          .thenReturn(Optional.of(mockedAuthority));

      unitUnderTest.generateWahllokalBenutzer(usersOfWahltag);

      val usernameCaptor = ArgumentCaptor.forClass(String.class);
      Mockito.verify(userModelMapper, Mockito.times(5))
          .toUser(eq(wahltagID), eq(user1), any(), any(), usernameCaptor.capture(), any());

      Assertions.assertThat(usernameCaptor.getAllValues())
          .allMatch(
              username -> username.matches("\\d\\d\\d\\d\\d\\d[A-Z]-" + user1.wahlbezirknummer()));
    }
  }

  @Nested
  class GetUserDetails {

    @Test
    void should_returnUserDetails_when_userIstFoundByName() {
      val username = "username";

      val mockedUser = new User();
      val mockedUserMappedToUserDetails =
          new org.springframework.security.core.userdetails.User(
              username, "", Collections.emptyList());

      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockedUser));
      Mockito.when(userModelMapper.toSpringSecurityUser(mockedUser))
          .thenReturn(mockedUserMappedToUserDetails);

      val result = unitUnderTest.getUserDetails(username);

      Assertions.assertThat(result).isSameAs(mockedUserMappedToUserDetails);
    }

    @Test
    void should_throwUserNotFoundException_when_userNotFound() {
      val username = "username";

      Mockito.when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

      Assertions.assertThatThrownBy(() -> unitUnderTest.getUserDetails(username))
          .isInstanceOf(UsernameNotFoundException.class)
          .hasMessageContaining(username.toUpperCase());
    }
  }

  private User createUserWithNonLocked(final boolean nonLocked) {
    val user = new User();

    user.setAccountNonLocked(nonLocked);

    return user;
  }

  private User createUserWithUsername(final String username) {
    val user = new User();

    user.setUsername(username);

    return user;
  }

  private LoginAttemptModel createLoginAttemptModel() {
    return new LoginAttemptModel(UUID.randomUUID(), "", 0, LocalDateTime.now());
  }

  private UserModel createUserModel() {
    val username = "Hansi";
    val email = "hansi@nixda.com";
    val userEnabled = true;
    val wahltagID = "wahltagID";
    val wahltag = LocalDate.now();
    val wahlbezirkID = "wahlbezirkID";
    val wahlbezirkNummer = "wahlbezirkNummer";
    val wahlbezirksArt = WahlbezirksartModel.BWB;
    val pin = "123";
    val authorities = Set.of("auth1", "auth2");
    val wbid_wahlnummer = "wbid_wahlnummer";
    val teamID = "teamID";
    return new UserModel(
        username,
        email,
        userEnabled,
        wahltagID,
        wahltag,
        wahlbezirkID,
        wahlbezirkNummer,
        wahlbezirksArt,
        pin,
        authorities,
        wbid_wahlnummer,
        teamID);
  }
}
