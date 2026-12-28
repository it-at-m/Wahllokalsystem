package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.stimmzettelerfassung.teamstatus;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.notNull;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelerfassung.status.StimmzettelerfassungStatusRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelerfassung.teamstatus.StimmzettelerfassungTeamStatusRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.stimmzettelerfassung.TeamBezirkUndWahlIDModel;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.security.BezirkIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.security.TeamIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.instancio.Instancio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE})
public class TeamStatusServiceSecurityTest {

  @MockitoBean TeamIDPermissionEvaluator teamIDPermissionEvaluator;

  @MockitoBean BezirkIDPermissionEvaluator bezirkIDPermissionEvaluator;

  @Autowired TeamStatusService unitUnderTest;

  @Autowired StimmzettelerfassungTeamStatusRepository teamStatusRepository;

  @Autowired StimmzettelerfassungStatusRepository stimmzettelerfassungStatusRepository;

  @AfterEach
  void teardown() {
    teamStatusRepository.deleteAll();
    stimmzettelerfassungStatusRepository.deleteAll();
  }

  @Nested
  class SaveTeamStatus {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_getAccess_when_requiredAuthorityIsPresent(final Runnable securitySetup) {
      securitySetup.run();

      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(teamIDPermissionEvaluator.tokenUserteamIdMatches(eq(teamID), notNull()))
          .thenReturn(true);
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.saveTeamStatus(id, ErfassungTeamStatusModel.REGISTRIERT));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(teamIDPermissionEvaluator.tokenUserteamIdMatches(eq(teamID), notNull()))
          .thenReturn(true);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.saveTeamStatus(id, ErfassungTeamStatusModel.REGISTRIERT))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButTeamIDEvaluatorReturnsFalse() {
      SecurityUtils.runWith(Authorities.ERFASSUNGSTEAM);

      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(teamIDPermissionEvaluator.tokenUserteamIdMatches(eq(teamID), notNull()))
          .thenReturn(false);
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(true);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.saveTeamStatus(id, ErfassungTeamStatusModel.REGISTRIERT))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void
        should_getAccess_when_allRequiredAuthoritiesArePresentWithTeamIDEvaluatorReturnsFalseButUserHasWahlvorstandAuthority() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(teamIDPermissionEvaluator.tokenUserteamIdMatches(eq(teamID), notNull()))
          .thenReturn(false);
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.saveTeamStatus(id, ErfassungTeamStatusModel.REGISTRIERT));
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButWahlbezirkIDEvaluatorReturnsFalse() {
      SecurityUtils.runWith(Authorities.ERFASSUNGSTEAM);

      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.saveTeamStatus(id, ErfassungTeamStatusModel.REGISTRIERT))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetTeamStimmzettelerfassungStatus {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_getAccess_when_requiredAuthorityIsPresent(final Runnable securitySetup) {
      securitySetup.run();

      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(teamIDPermissionEvaluator.tokenUserteamIdMatches(eq(teamID), notNull()))
          .thenReturn(true);
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(true);

      Assertions.assertThatNoException().isThrownBy(() -> unitUnderTest.getTeamStatus(id));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(teamIDPermissionEvaluator.tokenUserteamIdMatches(eq(teamID), notNull()))
          .thenReturn(true);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getTeamStatus(id))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButTeamIDEvaluatorReturnsFalse() {
      de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils.runWith(
          Authorities.ERFASSUNGSTEAM);

      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(true);
      Mockito.when(teamIDPermissionEvaluator.tokenUserteamIdMatches(eq(teamID), notNull()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getTeamStatus(id))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButWahlbezirkIDEvaluatorReturnsFalse() {
      de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils.runWith(
          Authorities.ERFASSUNGSTEAM);

      val teamID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new TeamBezirkUndWahlIDModel(teamID, wahlbezirkID, "wahlID");

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getTeamStatus(id))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetTeamStatusList {

    @Test
    void should_getAccess_when_requiredAuthorityIsPresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new BezirkUndWahlID(wahlID, wahlbezirkID);

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(true);

      Assertions.assertThatNoException().isThrownBy(() -> unitUnderTest.getTeamStatusList(id));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val wahlID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new BezirkUndWahlID(wahlID, wahlbezirkID);

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(true);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getTeamStatusList(id))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButWahlbezirkIDEvaluatorReturnsFalse() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlID = Instancio.create(String.class);
      val wahlbezirkID = Instancio.create(String.class);
      val id = new BezirkUndWahlID(wahlID, wahlbezirkID);

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getTeamStatusList(id))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
