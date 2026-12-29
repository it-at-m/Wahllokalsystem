package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.handbuch;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.common.WahlbezirkArt;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.common.WahltagIdUndWahlbezirksart;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.handbuch.Handbuch;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.handbuch.HandbuchRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.service.common.WahlbezirkArtModel;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import lombok.val;
import org.assertj.core.api.Assertions;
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

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles(profiles = TestConstants.SPRING_TEST_PROFILE)
public class HandbuchServiceSecurityTest {

  @Autowired HandbuchService handbuchService;

  @Autowired HandbuchRepository handbuchRepository;

  @BeforeEach
  void setup() {
    handbuchRepository.deleteAll();
    SecurityContextHolder.clearContext();
  }

  @Nested
  class GetHandbuch {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_getAccess_when_requiredAuthorityIsPresent(final Runnable securitySetup) {
      securitySetup.run();
      handbuchRepository.save(
          new Handbuch(
              new WahltagIdUndWahlbezirksart("wahltagID", WahlbezirkArt.UWB),
              "handbuch".getBytes()));

      val handbuchID = new HandbuchReferenceModel("wahltagID", WahlbezirkArtModel.UWB);
      Assertions.assertThatNoException().isThrownBy(() -> handbuchService.getHandbuch(handbuchID));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      val handbuchID = new HandbuchReferenceModel("wahltagID", WahlbezirkArtModel.UWB);
      Assertions.assertThatThrownBy(() -> handbuchService.getHandbuch(handbuchID))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetHandbuch {

    @Test
    void should_grantAccess_when_authoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val handbuchModelToSave =
          new HandbuchWriteModel(
              new HandbuchReferenceModel("wahltagID", WahlbezirkArtModel.UWB),
              "handbuch".getBytes());
      Assertions.assertThatNoException()
          .isThrownBy(() -> handbuchService.setHandbuch(handbuchModelToSave));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      val handbuchModelToSave =
          new HandbuchWriteModel(
              new HandbuchReferenceModel("wahltagID", WahlbezirkArtModel.UWB),
              "handbuch".getBytes());
      Assertions.assertThatThrownBy(() -> handbuchService.setHandbuch(handbuchModelToSave))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
