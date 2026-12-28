package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.ergebnisse;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.notNull;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.configuration.Profiles;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.ergebnisse.ErgebnisseRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.rest.common.StapelartDTO;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.rest.ergebnisse.ErgebnisseDTOMapper;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.common.StapelartModel;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.security.BezirkIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.util.ArrayList;
import lombok.val;
import org.assertj.core.api.Assertions;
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
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE, Profiles.DUMMY_CLIENTS})
class ErgebnisseServiceSecurityTest {

  @MockitoBean BezirkIDPermissionEvaluator bezirkIDPermissionEvaluator;

  @Autowired ErgebnisseService unitUnderTest;

  @Autowired ErgebnisseRepository ergebnisseRepository;

  @Autowired ErgebnisseDTOMapper ergebnisseDTOMapper;

  @AfterEach
  void teardown() {
    ergebnisseRepository.deleteAll();
  }

  @Nested
  class GetErgebnisse {

    @Test
    void should_getAccess_when_allRequiredAuthoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val ergebnisseReference =
          ergebnisseDTOMapper.toReferenceModel("wahlbezirkID", "wahlID", StapelartDTO.LTW_BZW_A);

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(ergebnisseReference.wahlbezirkID()), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.getErgebnisse(ergebnisseReference));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      Assertions.assertThatException()
          .isThrownBy(() ->
              unitUnderTest.getErgebnisse(
                  ergebnisseDTOMapper.toReferenceModel(
                      "wahlbezirkID", "wahlID", StapelartDTO.LTW_BZW_A)))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButBezirkIdDoesNotMatch() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";
      val ergebnisseReference =
          ergebnisseDTOMapper.toReferenceModel(wahlbezirkID, "wahlID", StapelartDTO.LTW_BZW_A);

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getErgebnisse(ergebnisseReference))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetAllErgebnisse {

    @Test
    void should_getAccess_when_allRequiredAuthoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlID = "wahlID";
      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.getAllErgebnisse(wahlID, wahlbezirkID));
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButBezirkIdDoesNotMatch() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlID = "wahlID";
      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getAllErgebnisse(wahlID, wahlbezirkID))
          .isInstanceOf(AccessDeniedException.class);
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val wahlID = "wahlID";
      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getAllErgebnisse(wahlID, wahlbezirkID))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class PostErgebnisse {

    @Test
    void should_getAccess_when_allRequiredAuthoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      val wahlbezirkID = "wahlbezirkID";
      val wahlID = "wahlID";
      val stapelartModel = StapelartModel.LTW_BZW_A;

      val ergebnisModel1 = new ErgebnisModel(null, null, null, 1, null);
      val newErgebnisModelList = new ArrayList<ErgebnisModel>();
      newErgebnisModelList.add(ergebnisModel1);

      val newErgebnisse =
          new ErgebnisseModel(wahlbezirkID, wahlID, stapelartModel, newErgebnisModelList);
      val newErgebnisseReference =
          new ErgebnisseReferenceModel(wahlbezirkID, wahlID, stapelartModel);

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.postErgebnisse(newErgebnisseReference, newErgebnisse));
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAthoritiesArePresentButBezirkIDEvaluatorReturnsFalse() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      val wahlbezirkID = "wahlbezirkID";
      val wahlID = "wahlID";
      val stapelartModel = StapelartModel.LTW_BZW_A;

      val newErgebnisModelList = new ArrayList<ErgebnisModel>();
      val newErgebnisse =
          new ErgebnisseModel(wahlbezirkID, wahlID, stapelartModel, newErgebnisModelList);
      val newErgebnisseReference =
          new ErgebnisseReferenceModel(wahlbezirkID, wahlID, stapelartModel);

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.postErgebnisse(newErgebnisseReference, newErgebnisse))
          .isInstanceOf(AccessDeniedException.class);
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val wahlbezirkID = "wahlbezirkID";
      val wahlID = "wahlID";
      val stapelartModel = StapelartModel.LTW_BZW_A;

      val newErgebnisModelList = new ArrayList<ErgebnisModel>();
      val newErgebnisse =
          new ErgebnisseModel(wahlbezirkID, wahlID, stapelartModel, newErgebnisModelList);
      val newErgebnisseReference =
          new ErgebnisseReferenceModel(wahlbezirkID, wahlID, stapelartModel);

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), notNull()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.postErgebnisse(newErgebnisseReference, newErgebnisse))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
