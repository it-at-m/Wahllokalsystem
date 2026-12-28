package de.muenchen.oss.wahllokalsystem.eaiservice.service.wahlvorstand;

import de.muenchen.oss.wahllokalsystem.eaiservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.eaiservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.eaiservice.exception.NotFoundException;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.wahlvorstand.dto.WahlvorstandsaktualisierungDTO;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.wahlvorstand.dto.WahlvorstandsmitgliedAktualisierungDTO;
import de.muenchen.oss.wahllokalsystem.eaiservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.val;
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
public class WahlvorstandServiceSecurityTest {

  @Autowired WahlvorstandService wahlvorstandService;

  @Nested
  class GetWahlvorstandForWahlbezirk {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      Assertions.assertThatException()
          .isThrownBy(
              () -> wahlvorstandService.getWahlvorstandForWahlbezirk(UUID.randomUUID().toString()))
          .isInstanceOf(NotFoundException.class);
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      Assertions.assertThatThrownBy(
              () -> wahlvorstandService.getWahlvorstandForWahlbezirk(UUID.randomUUID().toString()))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetAnwesenheit {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val aktualisierung =
          new WahlvorstandsaktualisierungDTO(
              UUID.randomUUID().toString(),
              Set.of(
                  new WahlvorstandsmitgliedAktualisierungDTO(UUID.randomUUID().toString(), false)),
              LocalDateTime.now());

      Assertions.assertThatException()
          .isThrownBy(() -> wahlvorstandService.setAnwesenheit(aktualisierung))
          .isInstanceOf(NotFoundException.class);
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      val aktualisierung =
          new WahlvorstandsaktualisierungDTO(
              UUID.randomUUID().toString(),
              Set.of(
                  new WahlvorstandsmitgliedAktualisierungDTO(UUID.randomUUID().toString(), false)),
              LocalDateTime.now());

      Assertions.assertThatThrownBy(() -> wahlvorstandService.setAnwesenheit(aktualisierung))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
