package de.muenchen.oss.wahllokalsystem.infomanagementservice.service.konfiguration;

import de.muenchen.oss.wahllokalsystem.infomanagementservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.domain.konfiguration.Konfiguration;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.domain.konfiguration.KonfigurationRepository;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.service.konfiguration.model.KonfigurationKonfigKey;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.service.konfiguration.model.KonfigurationSetModel;
import de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE})
public class KonfigurationServiceSecurityTest {

  @Autowired KonfigurationService konfigurationService;

  @Autowired KonfigurationRepository konfigurationRepository;

  @MockitoBean KonfigurationModelValidator konfigurationModelValidator;

  @BeforeEach
  void setup() {
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void teardown() {
    konfigurationRepository.deleteAll();
  }

  @Nested
  class GetKonfiguration {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_notThrowException_when_callingAuthorized(final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatNoException()
          .isThrownBy(
              () -> konfigurationService.getKonfiguration(KonfigurationKonfigKey.WILLKOMMENSTEXT));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatThrownBy(
              () -> konfigurationService.getKonfiguration(KonfigurationKonfigKey.WILLKOMMENSTEXT))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetKonfiguration {

    @Test
    void should_notThrowException_when_callingAuthorized() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val konfigurationSetModel =
          new KonfigurationSetModel("schluessel", "wert", "beschreibung", "standwert");

      Assertions.assertThatNoException()
          .isThrownBy(() -> konfigurationService.setKonfiguration(konfigurationSetModel));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      val konfigurationSetModel =
          new KonfigurationSetModel("schluessel", "wert", "beschreibung", "standwert");

      Assertions.assertThatThrownBy(
              () -> konfigurationService.setKonfiguration(konfigurationSetModel))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetAllKonfigurations {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_notThrowException_when_callingAuthorized(final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatNoException()
          .isThrownBy(() -> konfigurationService.getAllKonfigurations());
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatThrownBy(() -> konfigurationService.getAllKonfigurations())
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetKennbuchstabenListen {

    @Test
    void should_notThrowException_when_callingAuthorized() {
      konfigurationRepository.save(new Konfiguration("KENNBUCHSTABEN", "", "", ""));

      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      Assertions.assertThatNoException()
          .isThrownBy(() -> konfigurationService.getKennbuchstabenListen());
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.infomanagementservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      konfigurationRepository.save(new Konfiguration("KENNBUCHSTABEN", "", "", ""));

      Assertions.assertThatThrownBy(() -> konfigurationService.getKennbuchstabenListen())
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetKonfigurationUnauthorized {
    @Test
    void should_notThrowException_when_callingAuthorized() {
      SecurityContextHolder.clearContext();

      Assertions.assertThatNoException()
          .isThrownBy(
              () ->
                  konfigurationService.getKonfigurationUnauthorized(
                      KonfigurationKonfigKey.WILLKOMMENSTEXT));
    }
  }
}
