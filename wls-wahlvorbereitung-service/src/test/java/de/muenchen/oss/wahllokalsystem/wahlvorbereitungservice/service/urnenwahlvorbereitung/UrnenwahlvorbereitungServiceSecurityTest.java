package de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.service.urnenwahlvorbereitung;

import de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.service.common.WahlurneModel;
import de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.security.BezirkIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.util.List;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE})
public class UrnenwahlvorbereitungServiceSecurityTest {

  @MockitoBean BezirkIDPermissionEvaluator bezirkIDPermissionEvaluator;

  @Autowired UrnenwahlvorbereitungService unitUnderTest;

  @BeforeEach
  void setup() {
    SecurityContextHolder.clearContext();
  }

  @Nested
  class GetUrnenwahlvorbereitung {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.getUrnenwahlvorbereitung(wahlbezirkID));
    }

    @Test
    void should_throwAccessDeniedException_when_bezirkIDPermissionEvaluatorReturnsFalse() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.getUrnenwahlvorbereitung(wahlbezirkID))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void should_throwAccessDeniedException_when_noAuthoritiesPresent() {
      SecurityUtils.runWith();

      val wahlbezirkID = "wahlbezirkID";
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatThrownBy(() -> unitUnderTest.getUrnenwahlvorbereitung(wahlbezirkID))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetUrnenwahlvorbereitung {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";
      val modelToSet =
          new UrnenwahlvorbereitungModel(
              wahlbezirkID, 0, 0, 0, List.of(new WahlurneModel("wahlID", 1, true)));

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.setUrnenwahlvorbereitung(modelToSet));
    }

    @Test
    void should_throwAccessDeniedException_when_bezirkIDPermissionEvaluatorReturnsFalse() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";
      val modelToSet =
          new UrnenwahlvorbereitungModel(
              wahlbezirkID, 0, 0, 0, List.of(new WahlurneModel("wahlID", 1, true)));

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(false);

      Assertions.assertThatException()
          .isThrownBy(() -> unitUnderTest.setUrnenwahlvorbereitung(modelToSet))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void should_throwAccessDeniedException_when_noAuthoritiesPresent() {
      SecurityUtils.runWith();

      val wahlbezirkID = "wahlbezirkID";
      val modelToSet =
          new UrnenwahlvorbereitungModel(
              wahlbezirkID, 0, 0, 0, List.of(new WahlurneModel("wahlID", 1, true)));

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatThrownBy(() -> unitUnderTest.setUrnenwahlvorbereitung(modelToSet))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
