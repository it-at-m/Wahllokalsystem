package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.ungueltigewahlscheine;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.common.WahlbezirkArt;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.common.WahltagIdUndWahlbezirksart;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.ungueltigewahlscheine.UngueltigeWahlscheine;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.ungueltigewahlscheine.UngueltigeWahlscheineRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.service.common.WahlbezirkArtModel;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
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
public class UngueltigeWahlscheineServiceSecurityTest {

  @Autowired UngueltigeWahlscheineService unitUnderTest;

  @Autowired UngueltigeWahlscheineRepository ungueltigeWahlscheineRepository;

  @AfterEach
  void teardown() {
    ungueltigeWahlscheineRepository.deleteAll();
  }

  @Nested
  class GetUngueltigeWahlscheine {

    @Test
    void should_grantAccess_when_authoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      val ungueltigeWahlscheineToGet =
          new UngueltigeWahlscheine(
              new WahltagIdUndWahlbezirksart("wahltagID", WahlbezirkArt.UWB), "data".getBytes());
      ungueltigeWahlscheineRepository.save(ungueltigeWahlscheineToGet);

      val ungueltigeWahlscheineReferenceModel =
          new UngueltigeWahlscheineReferenceModel("wahltagID", WahlbezirkArtModel.UWB);

      Assertions.assertThatNoException()
          .isThrownBy(
              () -> unitUnderTest.getUngueltigeWahlscheine(ungueltigeWahlscheineReferenceModel));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val ungueltigeWahlscheineToGet =
          new UngueltigeWahlscheine(
              new WahltagIdUndWahlbezirksart("wahltagID", WahlbezirkArt.UWB), "data".getBytes());
      ungueltigeWahlscheineRepository.save(ungueltigeWahlscheineToGet);

      val ungueltigeWahlscheineReferenceModel =
          new UngueltigeWahlscheineReferenceModel("wahltagID", WahlbezirkArtModel.UWB);
      Assertions.assertThatThrownBy(
              () -> unitUnderTest.getUngueltigeWahlscheine(ungueltigeWahlscheineReferenceModel))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetUngueltigeWahlscheine {

    @Test
    void should_grantAccess_when_authoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      val writeModel =
          new UngueltigeWahlscheineWriteModel(
              new UngueltigeWahlscheineReferenceModel("wahltagID", WahlbezirkArtModel.BWB),
              "data".getBytes());
      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.setUngueltigeWahlscheine(writeModel));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val writeModel =
          new UngueltigeWahlscheineWriteModel(
              new UngueltigeWahlscheineReferenceModel("wahltagID", WahlbezirkArtModel.BWB),
              "data".getBytes());
      Assertions.assertThatThrownBy(() -> unitUnderTest.setUngueltigeWahlscheine(writeModel))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
