package de.muenchen.oss.wahllokalsystem.eaiservice.service.ergebnismeldung;

import de.muenchen.oss.wahllokalsystem.eaiservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.eaiservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.ergebnismeldung.dto.ErgebnismeldungDTO;
import de.muenchen.oss.wahllokalsystem.eaiservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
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
public class ErgebnismeldungServiceSecurityTest {

  @Autowired private ErgebnismeldungService ergebnismeldungService;

  @Nested
  class SaveErgebnismeldung {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val ergebnismeldungToSave =
          ErgebnismeldungDTO.builder()
              .wahlbezirkID("00000000-0000-0000-0000-000000000001")
              .wahlID("wahlID1")
              .build();

      Assertions.assertThatNoException()
          .isThrownBy(() -> ergebnismeldungService.saveErgebnismeldung(ergebnismeldungToSave));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.eaiservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      val ergebnismeldungToSave =
          ErgebnismeldungDTO.builder()
              .wahlbezirkID("00000000-0000-0000-0000-000000000001")
              .wahlID("wahlID1")
              .build();

      Assertions.assertThatException()
          .isThrownBy(() -> ergebnismeldungService.saveErgebnismeldung(ergebnismeldungToSave))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
