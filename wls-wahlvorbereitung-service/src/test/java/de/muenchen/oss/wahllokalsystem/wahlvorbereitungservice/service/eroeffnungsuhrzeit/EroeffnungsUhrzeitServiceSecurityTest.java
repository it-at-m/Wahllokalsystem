package de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.service.eroeffnungsuhrzeit;

import de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.security.BezirkIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDateTime;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE})
public class EroeffnungsUhrzeitServiceSecurityTest {

  @MockitoBean BezirkIDPermissionEvaluator bezirkIDPermissionEvaluator;

  @Autowired EroeffnungsUhrzeitService unitUnderTest;

  @BeforeEach
  void setup() {
    SecurityContextHolder.clearContext();
  }

  @Nested
  class GetEroeffnungsUhrzeit {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.getEroeffnungsUhrzeit(wahlbezirkID));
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
          .isThrownBy(() -> unitUnderTest.getEroeffnungsUhrzeit(wahlbezirkID))
          .isInstanceOf(AccessDeniedException.class);
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      val wahlbezirkID = "wahlbezirkID";
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatThrownBy(() -> unitUnderTest.getEroeffnungsUhrzeit(wahlbezirkID))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetEroeffnungsUhrzeit {

    @Test
    void should_notThrowException_when_givenAllAuthorities() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val wahlbezirkID = "wahlbezirkID";
      val modelToSet = new EroeffnungsUhrzeitModel(wahlbezirkID, LocalDateTime.now());

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.setEroeffnungsUhrzeit(modelToSet));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      val wahlbezirkID = "wahlbezirkID";
      val modelToSet = new EroeffnungsUhrzeitModel(wahlbezirkID, LocalDateTime.now());

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatThrownBy(() -> unitUnderTest.setEroeffnungsUhrzeit(modelToSet))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
