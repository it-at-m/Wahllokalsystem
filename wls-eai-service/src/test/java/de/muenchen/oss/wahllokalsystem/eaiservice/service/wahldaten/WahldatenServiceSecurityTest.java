package de.muenchen.oss.wahllokalsystem.eaiservice.service.wahldaten;

import de.muenchen.oss.wahllokalsystem.eaiservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.eaiservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.eaiservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDate;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE})
public class WahldatenServiceSecurityTest {

  @Autowired WahldatenService wahldatenService;

  @Nested
  class GetWahltage {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      Assertions.assertThatNoException()
          .isThrownBy(() -> wahldatenService.getWahltage(LocalDate.now()));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatException()
          .isThrownBy(() -> wahldatenService.getWahltage(LocalDate.now()))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetWahlen {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      Assertions.assertThatNoException()
          .isThrownBy(() -> wahldatenService.getWahlen(LocalDate.now(), "nummer"));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatException()
          .isThrownBy(() -> wahldatenService.getWahlen(LocalDate.now(), "nummer"))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetWahlbezirke {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      Assertions.assertThatNoException()
          .isThrownBy(() -> wahldatenService.getWahlbezirke(LocalDate.now(), "nummer"));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatException()
          .isThrownBy(() -> wahldatenService.getWahlbezirke(LocalDate.now(), "nummer"))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetWahlberechtigte {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      Assertions.assertThatNoException()
          .isThrownBy(() -> wahldatenService.getWahlberechtigte(UUID.randomUUID().toString()));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatException()
          .isThrownBy(() -> wahldatenService.getWahlberechtigte(UUID.randomUUID().toString()))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetBasisdaten {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      Assertions.assertThatNoException()
          .isThrownBy(() -> wahldatenService.getBasisdaten(LocalDate.now(), "nummer"));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatException()
          .isThrownBy(() -> wahldatenService.getBasisdaten(LocalDate.now(), "nummer"))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
