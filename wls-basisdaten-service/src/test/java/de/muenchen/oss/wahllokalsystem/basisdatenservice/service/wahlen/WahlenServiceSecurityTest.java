package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.wahlen;

import com.github.tomakehurst.wiremock.client.WireMock;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlen.Farbe;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlen.Wahl;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlen.WahlRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlen.Wahlart;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahltag.Wahltag;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahltag.WahltagRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles(TestConstants.SPRING_TEST_PROFILE)
@EnableWireMock
public class WahlenServiceSecurityTest {

  @Autowired WahlenService wahlenService;

  @Autowired WahltagRepository wahltagRepository;

  @Autowired WahlRepository wahlRepository;

  @Autowired ObjectMapper objectMapper;

  @BeforeEach
  void setup() {
    wahlRepository.deleteAll();
    SecurityContextHolder.clearContext();
  }

  @Nested
  class GetWahlen {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_getAccess_when_requiredAuthorityIsPresent(final Runnable securitySetup) {
      securitySetup.run();
      var searchingForWahltag =
          new Wahltag("wahltagID", LocalDate.now().plusMonths(1), "beschreibung1", "1");
      List<Wahl> mockedListOfEntities = createWahlEntities();
      wahltagRepository.save(searchingForWahltag);
      wahlRepository.saveAll(mockedListOfEntities);
      Assertions.assertThatNoException()
          .isThrownBy(() -> wahlenService.getWahlen(searchingForWahltag.getWahltagID()));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      var searchingForWahltag = new Wahltag("wahltagID", LocalDate.now(), "beschreibung10", "1");
      wahltagRepository.save(searchingForWahltag);
      val mockedListOfEntities = createWahlEntities();
      wahlRepository.saveAll(mockedListOfEntities);
      val eaiWahlen = createWahlModels();

      WireMock.stubFor(
          WireMock.get(
                  "/wahldaten/wahlen?forDate="
                      + searchingForWahltag.getWahltag().toString()
                      + "&withNummer=1")
              .willReturn(
                  WireMock.aResponse()
                      .withHeader("Content-Type", "application/json")
                      .withStatus(HttpStatus.OK.value())
                      .withBody(objectMapper.writeValueAsBytes(eaiWahlen))));

      Assertions.assertThatThrownBy(
              () -> wahlenService.getWahlen(searchingForWahltag.getWahltagID()))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class GetExistingWahlenOrderedByReihenfolge {

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithRequiredAuthority")
    void should_getAccess_when_requiredAuthorityIsPresent(final Runnable securitySetup) {
      securitySetup.run();
      var searchingForWahltag =
          new Wahltag("wahltagID", LocalDate.now().plusMonths(1), "beschreibung1", "1");
      List<Wahl> mockedListOfEntities = createWahlEntities();
      wahltagRepository.save(searchingForWahltag);
      wahlRepository.saveAll(mockedListOfEntities);

      Assertions.assertThatNoException()
          .isThrownBy(() -> wahlenService.getExistingWahlenOrderedByReihenfolge("wahltagID"));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      var searchingForWahltag = new Wahltag("wahltagID", LocalDate.now(), "beschreibung10", "1");
      wahltagRepository.save(searchingForWahltag);
      val mockedListOfEntities = createWahlEntities();
      wahlRepository.saveAll(mockedListOfEntities);

      Assertions.assertThatThrownBy(() ->
              wahlenService.getExistingWahlenOrderedByReihenfolge(
                  searchingForWahltag.getWahltagID()))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class PostWahlen {

    @Test
    void should_grantAccess_when_authoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      val wahltagID = "wahltagID";
      List<WahlModel> mockedListOfModels = createWahlModels();
      val wahlenToWrite = new WahlenWriteModel(wahltagID, mockedListOfModels);
      Assertions.assertThatNoException().isThrownBy(() -> wahlenService.postWahlen(wahlenToWrite));
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      val wahltagID = "wahltagID";
      List<WahlModel> mockedListOfModels = createWahlModels();
      val wahlenToWrite = new WahlenWriteModel(wahltagID, mockedListOfModels);

      Assertions.assertThatThrownBy(() -> wahlenService.postWahlen(wahlenToWrite))
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  @Nested
  class ResetWahlen {

    @Test
    void should_grantAccess_when_authoritiesArePresent() {
      SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
      Assertions.assertThatNoException().isThrownBy(() -> wahlenService.resetWahlen());
    }

    @ParameterizedTest
    @MethodSource(
        "de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.SecurityTestUtils#securitySetupsWithoutRequiredAuthority")
    void should_throwAccessDeniedException_when_requiredAuthorityIsMissing(
        final Runnable securitySetup) {
      securitySetup.run();
      Assertions.assertThatThrownBy(() -> wahlenService.resetWahlen())
          .isInstanceOf(AccessDeniedException.class);
    }
  }

  private List<Wahl> createWahlEntities() {
    Wahl wahl1 = new Wahl();
    wahl1.setWahlID("wahlid1");
    wahl1.setName("wahl1");
    wahl1.setNummer("0");
    wahl1.setFarbe(new Farbe(1, 1, 1));
    wahl1.setWahlart(Wahlart.BAW);
    wahl1.setReihenfolge(1);
    wahl1.setWaehlerverzeichnisNummer(1);
    wahl1.setWahltag(LocalDate.now().plusMonths(1));
    wahl1.setKennzeichen("B");

    Wahl wahl2 = new Wahl();
    wahl2.setWahlID("wahlid2");
    wahl2.setName("wahl2");
    wahl2.setNummer("1");
    wahl2.setFarbe(new Farbe(2, 2, 2));
    wahl2.setWahlart(Wahlart.LTW);
    wahl2.setReihenfolge(2);
    wahl2.setWaehlerverzeichnisNummer(2);
    wahl2.setWahltag(LocalDate.now().plusMonths(2));
    wahl2.setKennzeichen("L");

    Wahl wahl3 = new Wahl();
    wahl3.setWahlID("wahlid3");
    wahl3.setName("wahl3");
    wahl3.setNummer("2");
    wahl3.setFarbe(new Farbe(3, 3, 3));
    wahl3.setWahlart(Wahlart.EUW);
    wahl3.setReihenfolge(3);
    wahl3.setWaehlerverzeichnisNummer(3);
    wahl3.setWahltag(LocalDate.now().plusMonths(3));
    wahl3.setKennzeichen("E");
    List<Wahl> lw = new ArrayList<>();
    lw.add(wahl1);
    lw.add(wahl2);
    lw.add(wahl3);

    return lw;
  }

  private List<WahlModel> createWahlModels() {
    WahlModel wahl1 =
        new WahlModel(
            "wahlid1",
            "wahl1",
            1L,
            1L,
            LocalDate.now().plusMonths(1),
            WahlartModel.BAW,
            new FarbeModel(1, 1, 1),
            "0",
            "B");
    WahlModel wahl2 =
        new WahlModel(
            "wahlid2",
            "wahl2",
            2L,
            2L,
            LocalDate.now().plusMonths(2),
            WahlartModel.LTW,
            new FarbeModel(2, 2, 2),
            "1",
            "L");
    WahlModel wahl3 =
        new WahlModel(
            "wahlid3",
            "wahl3",
            3L,
            3L,
            LocalDate.now().plusMonths(3),
            WahlartModel.LTW,
            new FarbeModel(3, 3, 3),
            "2",
            "L");
    List<WahlModel> lw = new ArrayList<>();
    lw.add(wahl1);
    lw.add(wahl2);
    lw.add(wahl3);
    return lw;
  }
}
