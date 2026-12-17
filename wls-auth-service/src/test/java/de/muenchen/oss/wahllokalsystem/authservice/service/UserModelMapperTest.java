package de.muenchen.oss.wahllokalsystem.authservice.service;

import de.muenchen.oss.wahllokalsystem.authservice.domain.Authority;
import de.muenchen.oss.wahllokalsystem.authservice.domain.Permission;
import de.muenchen.oss.wahllokalsystem.authservice.domain.User;
import de.muenchen.oss.wahllokalsystem.authservice.domain.Wahlbezirksart;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import tools.jackson.databind.ObjectMapper;

class UserModelMapperTest {

  UserModelMapper unitUnderTest = Mappers.getMapper(UserModelMapper.class);

  @Nested
  class ToModel {

    @Test
    void should_returnNull_when_nullIsGiven() {
      Assertions.assertThat(unitUnderTest.toModel(null)).isNull();
    }

    @Test
    void should_returnModel_when_entityIsGiven() {
      val authorities =
          Set.of(
              new Authority(
                  "authority1",
                  Set.of(new Permission("permission11"), new Permission("permission12")),
                  Collections.emptySet()),
              new Authority(
                  "authority2",
                  Set.of(new Permission("permission21"), new Permission("permission22")),
                  Collections.emptySet()));
      val entityToMap =
          new User(
              "username",
              "password",
              "email",
              true,
              true,
              "wahltagID",
              LocalDate.now(),
              "wahlbezirkID",
              "wahlbezirkNummer",
              Wahlbezirksart.BWB,
              "pin",
              authorities,
              "wbdid_wahlnummer",
              "teamID");
      entityToMap.getAuthorities().forEach(authority -> authority.setUsers(Set.of(entityToMap)));

      val result = unitUnderTest.toModel(entityToMap);

      val expectedAuthorities =
          Set.of(
              "authority1",
              "authority2",
              "permission11",
              "permission12",
              "permission21",
              "permission22");
      val expectedResult =
          new UserModel(
              entityToMap.getUsername(),
              entityToMap.getEmail(),
              entityToMap.isUserEnabled(),
              entityToMap.getWahltagID(),
              entityToMap.getWahltag(),
              entityToMap.getWahlbezirkID(),
              entityToMap.getWahlbezirkNummer(),
              WahlbezirksartModel.BWB,
              entityToMap.getPin(),
              expectedAuthorities,
              entityToMap.getWbid_wahlnummer(),
              entityToMap.getTeamID());

      Assertions.assertThat(result).isEqualTo(expectedResult);
    }
  }

  @Nested
  class PermissionsAndRoleOfAuthoritiesToAuthorities {

    @Test
    void should_returnNull_when_nullIsGiven() {
      Assertions.assertThat(unitUnderTest.permissionsAndRoleOfAuthoritiesToAuthorities(null))
          .isNull();
    }

    @Test
    void should_returnSetWithPermissions_when_authoritiesWithPermissionsAreGiven() {
      val authorities =
          Set.of(
              new Authority(
                  "authority1",
                  Set.of(new Permission("permission11"), new Permission("permission12")),
                  Collections.emptySet()),
              new Authority(
                  "authority2",
                  Set.of(new Permission("permission21"), new Permission("permission22")),
                  Collections.emptySet()));

      val result = unitUnderTest.permissionsAndRoleOfAuthoritiesToAuthorities(authorities);

      Assertions.assertThat(result)
          .containsExactlyInAnyOrder(
              "authority1",
              "authority2",
              "permission11",
              "permission12",
              "permission21",
              "permission22");
    }
  }

  @Nested
  class ToUser {

    @Test
    void should_mapToEntity_when_allParametersAreGiven() {
      val wahltagID = "wahltagID";
      final Set<Authority> authoritiesToLink = Collections.emptySet();
      val pin = "pin";
      val username = "username";
      val userInfo = createWahlbezirksartModelWithAllDataSet(WahlbezirksartModel.UWB);
      val teamID = "teamID";

      val result =
          unitUnderTest.toUser(wahltagID, userInfo, authoritiesToLink, pin, username, teamID);

      val expectedResult =
          new User(
              username,
              "dummy",
              "dummy@dummy.local",
              false,
              true,
              wahltagID,
              userInfo.wahltag(),
              userInfo.wahlbezirkID(),
              userInfo.wahlbezirknummer(),
              Wahlbezirksart.UWB,
              pin,
              authoritiesToLink,
              """
              {"wbid_wahlnummer":[{"wahlbezirkID":"wahlbezirkID","wahlnummer":"1","wahlID":"wahlID"}]}
              """
                  .trim(),
              teamID);
      Assertions.assertThat(result).usingRecursiveComparison().isEqualTo(expectedResult);
    }

    private WahllokalUserInfoModel createWahlbezirksartModelWithAllDataSet(
        final WahlbezirksartModel wahlbezirkArt) {
      val userInfoModel =
          new WahllokalUserInfoModel(
              "wahlbezirkNummer",
              LocalDate.now(),
              "wahlbezirkID",
              wahlbezirkArt,
              List.of(new WbidWahlnummerModel("wahlbezirkID", "1", "wahlID")));
      Assertions.assertThat(userInfoModel).hasNoNullFieldsOrProperties();
      return userInfoModel;
    }
  }

  @Nested
  class WbidWahlnummerToJson {

    @Test
    void should_preserveWrapperAndExactFieldNames_when_multipleEntriesAreGiven() {
      val entries =
          List.of(
              new WbidWahlnummerModel("wbz1", "01", "wahl1"),
              new WbidWahlnummerModel("wbz2", "02", "wahl2"));

      val result = unitUnderTest.wbidWahlnummerToJson(entries);

      Assertions.assertThat(new ObjectMapper().readTree(result))
          .isEqualTo(
              new ObjectMapper()
                  .readTree(
                      """
                      {"wbid_wahlnummer":[
                        {"wahlbezirkID":"wbz1","wahlnummer":"01","wahlID":"wahl1"},
                        {"wahlbezirkID":"wbz2","wahlnummer":"02","wahlID":"wahl2"}
                      ]}
                      """));
    }

    @Test
    void should_returnNull_when_listIsNull() {
      Assertions.assertThat(unitUnderTest.wbidWahlnummerToJson(null)).isNull();
    }

    @Test
    void should_returnWrapperWithEmptyArray_when_listIsEmpty() {
      Assertions.assertThat(unitUnderTest.wbidWahlnummerToJson(List.of()))
          .isEqualTo("{\"wbid_wahlnummer\":[]}");
    }
  }

  @Nested
  class ToSpringSecurityUser {

    @Test
    void should_mapToUser_when_allTargetRequiredPropertiesAreGiven() {
      val username = "username";
      val password = "password";

      val userTopMap = new User();
      userTopMap.setUsername(username);
      userTopMap.setPassword(password);
      userTopMap.setAccountNonLocked(true);
      userTopMap.setAuthorities(
          Set.of(
              new Authority("authority1", Collections.emptySet(), Collections.emptySet()),
              new Authority("authority2", Collections.emptySet(), Collections.emptySet())));

      val result = unitUnderTest.toSpringSecurityUser(userTopMap);

      val expectedAuthorities =
          Set.of(
              new SimpleGrantedAuthority("authority1"), new SimpleGrantedAuthority("authority2"));
      val expectedResult =
          new org.springframework.security.core.userdetails.User(
              username, password, true, true, true, true, expectedAuthorities);

      Assertions.assertThat(result).usingRecursiveComparison().isEqualTo(expectedResult);
    }

    @Test
    void should_mapToUserWithEmptyStringForPassword_when_userPasswordIsNull() {
      val userTopMap = new User();
      userTopMap.setUsername("username");
      userTopMap.setPassword(null);
      userTopMap.setAuthorities(Collections.emptySet());

      val result = unitUnderTest.toSpringSecurityUser(userTopMap);

      Assertions.assertThat(result.getPassword()).isEmpty();
    }
  }

  @Nested
  class AuthoritiesToGrantedAuthorities {

    @Test
    void should_returnSetOfGrantedAuthorities_when_setOfAuthoritiesIsGiven() {
      val authoritiesToMap =
          Set.of(
              new Authority("authority1", Collections.emptySet(), Collections.emptySet()),
              new Authority("authority2", Collections.emptySet(), Collections.emptySet()));

      val result = unitUnderTest.authoritiesToGrantedAuthorities(authoritiesToMap);

      val expectedResult =
          Set.of(
              new SimpleGrantedAuthority("authority1"), new SimpleGrantedAuthority("authority2"));
      Assertions.assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void should_returnEmptySet_when_parameterIsNull() {
      Assertions.assertThat(unitUnderTest.authoritiesToGrantedAuthorities(null)).isEmpty();
    }
  }
}
