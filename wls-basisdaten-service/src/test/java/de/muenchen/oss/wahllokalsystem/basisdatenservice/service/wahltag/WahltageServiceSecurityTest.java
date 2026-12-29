package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.wahltag;

import com.github.tomakehurst.wiremock.client.WireMock;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahltag.Wahltag;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahltag.WahltagRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.eai.aou.model.WahltagDTO;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDate;
import java.util.Set;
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
public class WahltageServiceSecurityTest {

  @Autowired WahltageService wahltageService;

  @Autowired WahltagRepository wahltagRepository;

  @Autowired ObjectMapper objectMapper;

  @AfterEach
  void teardown() {
    wahltagRepository.deleteAll();
  }

  @Nested
  class GetWahltage {

    @Test
    void should_grantAccess_when_authoritiesArePresent() throws Exception {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);

      String requestDate = LocalDate.now().minusMonths(3).toString();
      val eaiWahltage = createClientWahltageDTO();

      WireMock.stubFor(
          WireMock.get("/wahldaten/wahltage?includingSince=" + requestDate)
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(objectMapper.writeValueAsBytes(eaiWahltage))));

      Assertions.assertThatNoException().isThrownBy(() -> wahltageService.getWahltage());
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();

      String requestDate = LocalDate.now().minusMonths(3).toString();
      val eaiWahltage = createClientWahltageDTO();

      WireMock.stubFor(
          WireMock.get("/wahldaten/wahltage?includingSince=" + requestDate)
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(objectMapper.writeValueAsBytes(eaiWahltage))));

      Assertions.assertThatException()
          .isThrownBy(() -> wahltageService.getWahltage())
          .isInstanceOf(AccessDeniedException.class);
    }

    private Set<WahltagDTO> createClientWahltageDTO() {
      val wahltag1 = new WahltagDTO();
      wahltag1.setIdentifikator("identifikatorWahltag1");
      wahltag1.setBeschreibung("beschreibungWahltag1");
      wahltag1.setNummer("nummerWahltag1");
      wahltag1.setTag(LocalDate.now().minusMonths(2));

      val wahltag2 = new WahltagDTO();
      wahltag2.setIdentifikator("identifikatorWahltag2");
      wahltag2.setBeschreibung("beschreibungWahltag2");
      wahltag2.setNummer("nummerWahltag2");
      wahltag2.setTag(LocalDate.now().minusMonths(1));

      val wahltag3 = new WahltagDTO();
      wahltag3.setIdentifikator("identifikatorWahltag3");
      wahltag3.setBeschreibung("beschreibungWahltag3");
      wahltag3.setNummer("nummerWahltag3");
      wahltag3.setTag(LocalDate.now().plusMonths(1));

      return Set.of(wahltag3, wahltag2, wahltag1);
    }
  }

  @Nested
  class GetWahltagByID {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_getAccess_when_requiredAuthorityIsPresent(final Runnable securitySetup) {
      securitySetup.run();
      val savedWahltag =
          wahltagRepository.save(new Wahltag("wahltagID", LocalDate.now(), "Beschreibung", "0"));

      Assertions.assertThatNoException()
          .isThrownBy(() -> wahltageService.getWahltagByID(savedWahltag.getWahltagID()));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      try {
        val savedWahltag =
            wahltagRepository.save(new Wahltag("wahltagID", LocalDate.now(), "Beschreibung", "0"));

        Assertions.assertThatException()
            .isThrownBy(() -> wahltageService.getWahltagByID(savedWahltag.getWahltagID()))
            .isInstanceOf(AccessDeniedException.class);
      } finally {
        teardown();
      }
    }
  }
}
