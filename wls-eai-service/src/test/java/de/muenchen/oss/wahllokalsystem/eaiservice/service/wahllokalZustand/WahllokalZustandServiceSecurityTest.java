package de.muenchen.oss.wahllokalsystem.eaiservice.service.wahllokalZustand;

import de.muenchen.oss.wahllokalsystem.eaiservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.eaiservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.wahllokalzustand.dto.WahllokalZustandDTO;
import java.time.LocalDateTime;
import java.util.Collections;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE})
public class WahllokalZustandServiceSecurityTest {

  @Autowired WahllokalZustandService wahllokalZustandService;

  @Nested
  class SetWahllokalZustand {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_notThrowException_when_callingAuthorized(final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatNoException()
          .isThrownBy(() ->
              wahllokalZustandService.setWahllokalZustand(
                  new WahllokalZustandDTO(
                      "2853ba2d-baaa-49ee-93f7-a653d17d6a72", null, null, Collections.emptySet())));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatThrownBy(() ->
              wahllokalZustandService.setWahllokalZustand(
                  new WahllokalZustandDTO(
                      "2853ba2d-baaa-49ee-93f7-a653d17d6a72", null, null, Collections.emptySet())))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetWahllokalZustandLastSeen {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_notThrowException_when_callingAuthorized(final Runnable securitySetup) {
      securitySetup.run();
      Assertions.assertThatNoException()
          .isThrownBy(() ->
              wahllokalZustandService.setWahllokalZustandLastSeen(
                  "2853ba2d-baaa-49ee-93f7-a653d17d6a72", "A", LocalDateTime.now()));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatThrownBy(() ->
              wahllokalZustandService.setWahllokalZustandLastSeen(
                  "2853ba2d-baaa-49ee-93f7-a653d17d6a72", "A", null))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetWahllokalZustandLetzteAbmeldung {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_notThrowException_when_callingAuthorized(final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatNoException()
          .isThrownBy(() ->
              wahllokalZustandService.setWahllokalZustandLetzteAbmeldung(
                  "2853ba2d-baaa-49ee-93f7-a653d17d6a72", "A", LocalDateTime.now()));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatThrownBy(() ->
              wahllokalZustandService.setWahllokalZustandLetzteAbmeldung(
                  "2853ba2d-baaa-49ee-93f7-a653d17d6a72", "A", null))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
