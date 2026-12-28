package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.kopfdaten;

import com.github.tomakehurst.wiremock.client.WireMock;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.kopfdaten.KopfdatenRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.eai.aou.model.BasisdatenDTO;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.eai.infomanagement.model.KonfigurierterWahltagDTO;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.MockDataFactory;
import de.muenchen.oss.wahllokalsystem.wls.common.security.BezirkIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDate;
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
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles(TestConstants.SPRING_TEST_PROFILE)
@EnableWireMock
public class KopfdatenServiceSecurityTest {

  @Autowired KopfdatenService kopfdatenService;

  @Autowired KopfdatenRepository kopfdatenRepository;

  @Autowired ObjectMapper objectMapper;

  @MockitoBean BezirkIDPermissionEvaluator bezirkIDPermissionEvaluator;

  @Nested
  class GetKopfdaten {

    @AfterEach
    void teardown() {
      kopfdatenRepository.deleteAll();
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_getAccess_when_requiredAuthorityIsPresent(final Runnable securitySetup) {
      securitySetup.run();
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(Mockito.any(), Mockito.any()))
          .thenReturn(true);

      // mock infomanagement konfigurierterWahltag
      KonfigurierterWahltagDTO infomanagementKonfigurierterWahltag =
          MockDataFactory.createClientKonfigurierterWahltagDTO(
              LocalDate.now().plusMonths(1), KonfigurierterWahltagDTO.WahltagStatusEnum.AKTIV);
      WireMock.stubFor(
          WireMock.get("/businessActions/konfigurierterWahltag")
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(
                          objectMapper.writeValueAsBytes(infomanagementKonfigurierterWahltag))));

      val wahlID = "wahlID1";
      val wahlbezirkID = "wahlbezirkID1_1";

      BasisdatenDTO eaiBasisdaten =
          MockDataFactory.createClientBasisdatenDTO(LocalDate.now().plusMonths(1));
      WireMock.stubFor(
          WireMock.get(
                  "/wahldaten/basisdaten?forDate="
                      + LocalDate.now().plusMonths(1)
                      + "&withNummer=nummerWahltag")
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(objectMapper.writeValueAsBytes(eaiBasisdaten))));

      Assertions.assertThatNoException()
          .isThrownBy(
              () -> kopfdatenService.getKopfdaten(new BezirkUndWahlID(wahlID, wahlbezirkID)));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(Mockito.any(), Mockito.any()))
          .thenReturn(true);
      // mock infomanagement konfigurierterWahltag
      KonfigurierterWahltagDTO infomanagementKonfigurierterWahltag =
          MockDataFactory.createClientKonfigurierterWahltagDTO(
              LocalDate.now().plusMonths(1), KonfigurierterWahltagDTO.WahltagStatusEnum.AKTIV);
      WireMock.stubFor(
          WireMock.get("/businessActions/konfigurierterWahltag")
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(
                          objectMapper.writeValueAsBytes(infomanagementKonfigurierterWahltag))));

      val wahlID = "wahlID1";
      val wahlbezirkID = "wahlbezirkID1_1";

      BasisdatenDTO eaiBasisdaten =
          MockDataFactory.createClientBasisdatenDTO(LocalDate.now().plusMonths(1));
      WireMock.stubFor(
          WireMock.get(
                  "/wahldaten/basisdaten?forDate="
                      + LocalDate.now().plusMonths(1)
                      + "&withNummer=nummerWahltag")
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(objectMapper.writeValueAsBytes(eaiBasisdaten))));

      Assertions.assertThatException()
          .isThrownBy(
              () -> kopfdatenService.getKopfdaten(new BezirkUndWahlID(wahlID, wahlbezirkID)))
          .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void should_throwException_when_givenAllAuthoritiesButWahlbezirkIDDoesNotMatch() {
      Mockito.when(
              bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(Mockito.any(), Mockito.any()))
          .thenReturn(false);
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      BezirkUndWahlID bezirkUndWahlID = new BezirkUndWahlID("wahlID01", "wahlbezirkID01");
      Assertions.assertThatExceptionOfType(AccessDeniedException.class)
          .isThrownBy(() -> kopfdatenService.getKopfdaten(bezirkUndWahlID))
          .withMessageStartingWith("Access Denied");
    }
  }
}
