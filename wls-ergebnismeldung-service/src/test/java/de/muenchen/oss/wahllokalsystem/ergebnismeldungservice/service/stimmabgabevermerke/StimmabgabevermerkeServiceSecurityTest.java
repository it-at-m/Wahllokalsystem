package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.stimmabgabevermerke;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmabgabevermerke.StimmabgabevermerkeRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.security.BezirkIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkIDUndWaehlerverzeichnisNummer;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.util.Collections;
import java.util.Set;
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
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE})
public class StimmabgabevermerkeServiceSecurityTest {

  @MockitoBean BezirkIDPermissionEvaluator bezirkIDPermissionEvaluator;

  @Autowired StimmabgabevermerkeService stimmabgabevermerkeService;

  @Autowired StimmabgabevermerkeRepository stimmabgabevermerkeRepository;

  @AfterEach
  void teardown() {
    stimmabgabevermerkeRepository.deleteAll();
  }

  @Nested
  class GetStimmabgabevermerke {

    @Test
    void should_getAccess_when_allRequiredAuthoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(
              () -> stimmabgabevermerkeService.getStimmabgabevermerke(wahlbezirkID, "wahlID", 0L));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), any()))
          .thenReturn(true);

      Assertions.assertThatThrownBy(
              () -> stimmabgabevermerkeService.getStimmabgabevermerke(wahlbezirkID, "wahlID", 0L))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButBezirkIDCheckReturnsFalse() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), any()))
          .thenReturn(false);

      Assertions.assertThatThrownBy(
              () -> stimmabgabevermerkeService.getStimmabgabevermerke(wahlbezirkID, "wahlID", 0L))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class PostStimmabgabevermerke {

    @Test
    void should_getAccess_when_allRequiredAuthoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";
      val id = new BezirkIDUndWaehlerverzeichnisNummer(wahlbezirkID, 0L);

      Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(
              () -> stimmabgabevermerkeService.postStimmabgabevermerke(createSavableModel(id)));
    }

    @Test
    void
        should_throwAccessDeniedException_when_allRequiredAuthoritiesArePresentButBezirkIDCheckReturnsFalse() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";
      val id = new BezirkIDUndWaehlerverzeichnisNummer(wahlbezirkID, 0L);

      Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), any()))
          .thenReturn(false);

      Assertions.assertThatThrownBy(
              () -> stimmabgabevermerkeService.postStimmabgabevermerke(createSavableModel(id)))
          .isInstanceOf(AccessDeniedException.class);
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val wahlbezirkID = "wahlbezirkID";
      val id = new BezirkIDUndWaehlerverzeichnisNummer(wahlbezirkID, 0L);

      Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(eq(wahlbezirkID), any()))
          .thenReturn(true);

      Assertions.assertThatThrownBy(
              () -> stimmabgabevermerkeService.postStimmabgabevermerke(createSavableModel(id)))
          .isInstanceOf(AccessDeniedException.class);
    }

    private StimmabgabevermerkeModel createSavableModel(
        final BezirkIDUndWaehlerverzeichnisNummer id) {
      val eingenommeneWahlscheine =
          Set.of(new EingenommenerWahlscheinModel(0L, StimmzettelartModel.BEIDE));

      return new StimmabgabevermerkeModel(
          id.getWahlbezirkID(),
          "wahlID",
          id.getWaehlerverzeichnisNummer(),
          Collections.emptySet(),
          eingenommeneWahlscheine);
    }
  }
}
