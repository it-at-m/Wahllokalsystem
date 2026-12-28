package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.wahlbezirke;

import com.github.tomakehurst.wiremock.client.WireMock;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlbezirke.WahlbezirkRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlen.WahlRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahltag.WahltagRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.MockDataFactory;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDate;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles(TestConstants.SPRING_TEST_PROFILE)
@EnableWireMock
public class WahlbezirkeServiceSecurityTest {

  @Autowired WahlbezirkeService wahlbezirkeService;

  @Autowired WahlbezirkRepository wahlbezirkRepository;

  @Autowired WahltagRepository wahltagRepository;

  @Autowired WahlRepository wahlRepository;

  @Autowired ObjectMapper objectMapper;

  @Nested
  class GetWahlbezirke {

    @AfterEach
    void teardown() {
      wahlbezirkRepository.deleteAll();
      wahlRepository.deleteAll();
      wahltagRepository.deleteAll();
    }

    @Test
    void should_grantAccess_when_authoritiesArePresent() throws Exception {
      initRepositoryForSearchingWahlbezirke(true);
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      val forWahltagDate = LocalDate.now().minusMonths(2);
      val wahltagID = "_identifikatorWahltag1";
      val wahltagNummer = "nummerWahltag1";

      val eaiWahlbezirke = MockDataFactory.createSetOfClientWahlbezirkDTO(forWahltagDate);
      WireMock.stubFor(
          WireMock.get(
                  "/wahldaten/wahlbezirk?forDate="
                      + forWahltagDate
                      + "&withNummer="
                      + wahltagNummer)
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(objectMapper.writeValueAsBytes(eaiWahlbezirke))));

      Assertions.assertThatNoException()
          .isThrownBy(() -> wahlbezirkeService.getWahlbezirke(wahltagID));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      initRepositoryForSearchingWahlbezirke(false);

      val forWahltagDate = LocalDate.now().minusMonths(2);
      val wahltagID = "_identifikatorWahltag1";
      val wahltagNummer = "nummerWahltag1";

      val eaiWahlbezirke = MockDataFactory.createSetOfClientWahlbezirkDTO(forWahltagDate);
      WireMock.stubFor(
          WireMock.get(
                  "/wahldaten/wahlbezirk?forDate="
                      + forWahltagDate
                      + "&withNummer="
                      + wahltagNummer)
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(objectMapper.writeValueAsBytes(eaiWahlbezirke))));

      Assertions.assertThatException()
          .isThrownBy(() -> wahlbezirkeService.getWahlbezirke(wahltagID))
          .isInstanceOf(AccessDeniedException.class);
    }

    private void initRepositoryForSearchingWahlbezirke(boolean hasDataWahlbezirkRepo) {
      wahlbezirkRepository.deleteAll();
      if (hasDataWahlbezirkRepo) {
        wahlbezirkRepository.saveAll(
            MockDataFactory.createListOfWahlbezirkEntity("", LocalDate.now().plusMonths(1)));
      }
      val repoWahltage = MockDataFactory.createWahltagList("");
      wahltagRepository.saveAll(repoWahltage);
      val wahlen = MockDataFactory.createWahlEntityList();
      wahlRepository.saveAll(wahlen);
    }
  }
}
