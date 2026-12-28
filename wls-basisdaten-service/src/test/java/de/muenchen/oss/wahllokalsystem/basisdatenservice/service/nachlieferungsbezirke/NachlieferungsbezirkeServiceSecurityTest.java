package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.nachlieferungsbezirke;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.common.WahltagIdUndWahlbezirkId;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.nachlieferungsbezirke.Nachlieferungsbezirk;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.nachlieferungsbezirke.NachlieferungsbezirkeRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.security.BezirkIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.util.List;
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
public class NachlieferungsbezirkeServiceSecurityTest {

  @Autowired NachlieferungsbezirkeService unitUnderTest;

  @Autowired NachlieferungsbezirkeRepository nachlieferungsbezirkeRepository;

  @MockitoBean BezirkIDPermissionEvaluator bezirkIDPermissionEvaluator;

  @AfterEach
  void teardown() {
    nachlieferungsbezirkeRepository.deleteAll();
  }

  @Nested
  class IsNachlieferungsbezirk {

    @Test
    void should_grantAccess_when_authoritiesArePresent() {
      val wahltagID = "wahltagID";
      val wahlbezirkID = "wahlbezirkID";

      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatNoException()
          .isThrownBy(() -> unitUnderTest.isNachlieferungsbezirk(wahltagID, wahlbezirkID));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val wahltagID = "wahltagID";
      val wahlbezirkID = "wahlbezirkID";

      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(true);

      Assertions.assertThatThrownBy(
              () -> unitUnderTest.isNachlieferungsbezirk(wahltagID, wahlbezirkID))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void should_throwAccessDeniedException_when_bezirkIDPermissionEvaluatorReturnsFalse() {
      val wahltagID = "wahltagID";
      val wahlbezirkID = "wahlbezirkID";

      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(
                  Mockito.eq(wahlbezirkID), Mockito.any()))
          .thenReturn(false);

      Assertions.assertThatThrownBy(
              () -> unitUnderTest.isNachlieferungsbezirk(wahltagID, wahlbezirkID))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class SetNachlieferungsbezirke {

    @Test
    void should_grantAccess_when_authoritiesArePresent() {
      val wahltagID = "wahltagID";
      val nachlieferungsbezirke = List.of("wahlbezirkID");

      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      Assertions.assertThatNoException()
          .isThrownBy(
              () -> unitUnderTest.setNachlieferungsbezirke(wahltagID, nachlieferungsbezirke));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val wahltagID = "wahltagID";
      val wahlbezirkID = "wahlbezirkID";
      val nachlieferungsbezirke = List.of(wahlbezirkID);

      nachlieferungsbezirkeRepository.save(
          new Nachlieferungsbezirk(new WahltagIdUndWahlbezirkId(wahltagID, wahlbezirkID)));

      Assertions.assertThatThrownBy(
              () -> unitUnderTest.setNachlieferungsbezirke(wahltagID, nachlieferungsbezirke))
          .isInstanceOf(AccessDeniedException.class);
    }
  }
}
