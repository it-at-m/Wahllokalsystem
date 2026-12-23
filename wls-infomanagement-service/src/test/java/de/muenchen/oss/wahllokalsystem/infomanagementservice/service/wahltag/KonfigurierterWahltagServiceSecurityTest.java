package de.muenchen.oss.wahllokalsystem.infomanagementservice.service.wahltag;

import de.muenchen.oss.wahllokalsystem.infomanagementservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.domain.wahltag.KonfigurierterWahltagRepository;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDate;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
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
class KonfigurierterWahltagServiceSecurityTest {

  @Autowired KonfigurierterWahltagService unitUnderTest;

  @Autowired KonfigurierterWahltagRepository konfigurierterWahltagRepository;

  @AfterEach
  void teardown() {
    konfigurierterWahltagRepository.deleteAll();
  }

  @Nested
  class GetKonfigurierterWahltag {

    @Test
    void should_notThrowException_when_allAuthoritiesAreGiven() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      Assertions.assertThatNoException().isThrownBy(() -> unitUnderTest.getKonfigurierterWahltag());
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getKonfigurierterWahltag())
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetKonfigurierterWahltag {

    @Test
    void should_notThrowException_when_allAuthoritiesAreGiven() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      val konfigurierterWahltag =
          new KonfigurierterWahltagModel(LocalDate.now(), "wahltagID", false, "0");
      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.setKonfigurierterWahltag(konfigurierterWahltag));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val konfigurierterWahltag =
          new KonfigurierterWahltagModel(LocalDate.now(), "wahltagID", false, "0");
      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.setKonfigurierterWahltag(konfigurierterWahltag))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class DeleteKonfigurierterWahltag {

    @Test
    void should_notThrowException_when_allAuthoritiesAreGiven() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.deleteKonfigurierterWahltag("wahltagID"));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.deleteKonfigurierterWahltag("wahltagID"))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetKonfigurierteWahltage {

    @Test
    void should_notThrowException_when_allAuthoritiesAreGiven() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      Assertions.assertThatNoException().isThrownBy(() -> unitUnderTest.getKonfigurierteWahltage());
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getKonfigurierteWahltage())
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
