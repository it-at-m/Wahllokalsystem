/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.basisdatenservice.configuration;

import static de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants.SPRING_NO_SECURITY_PROFILE;
import static de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants.SPRING_TEST_PROFILE;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlen.WahlRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahltag.Wahltag;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahltag.WahltagRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.rest.wahlen.FarbeDTO;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.rest.wahlen.WahlDTO;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.rest.wahlen.WahlartDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(
    classes = {MicroServiceApplication.class},
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
      "spring.datasource.url=jdbc:h2:mem:testexample;DB_CLOSE_ON_EXIT=FALSE;MODE=LEGACY",
      "refarch.gracefulshutdown.pre-wait-seconds=0"
    })
@ActiveProfiles(profiles = {SPRING_TEST_PROFILE, SPRING_NO_SECURITY_PROFILE})
class UnicodeConfigurationTest {

  private static final String WAHLEN_ENDPOINT_URL = "/businessActions/wahlen/";

  /** Decomposed string: String "Ä-é" represented with unicode letters "A◌̈-e◌́" */
  private static final String TEXT_ATTRIBUTE_DECOMPOSED = "\u0041\u0308-\u0065\u0301";

  /** Composed string: String "Ä-é" represented with unicode letters "Ä-é". */
  private static final String TEXT_ATTRIBUTE_COMPOSED = "\u00c4-\u00e9";

  @Autowired private RestTestClient restTestClient;

  @Autowired private WahlRepository wahlRepository;

  @Autowired WahltagRepository wahltagRepository;

  @Test
  void should_addCacheControlHeader_when_requestingEndpoint() {
    restTestClient
        .get()
        .uri("/v3/api-docs")
        .exchange()
        .expectStatus()
        .isOk()
        .expectHeader()
        .valueEquals(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
  }

  @Test
  void should_testForNfcNormalization_when_givenComposedString() {

    // Persist entity with decomposed string
    // wahltag required for next step to store a list of wahlen
    var searchingForWahltag = new Wahltag("wahltagID", LocalDate.now(), "beschreibung5", "1");
    wahltagRepository.save(searchingForWahltag);
    // create a list of Wahl with only one Wahl containing the TEXT_ATTRIBUTE_DECOMPOSED as 'name'
    val wahlDTOList = createControllerListOfWahlDTO(searchingForWahltag);
    Assertions.assertThat(wahlDTOList.getFirst().name())
        .hasSize(TEXT_ATTRIBUTE_DECOMPOSED.length());
    // store list of Wahl
    restTestClient
        .post()
        .uri(WAHLEN_ENDPOINT_URL + searchingForWahltag.getWahltagID())
        .body(wahlDTOList)
        .exchange()
        .expectStatus()
        .is2xxSuccessful();

    // Get the one and only Wahl from repo which now should contain a composed string in the 'name'
    // attribute
    val wahl = wahlRepository.findById("wahlID1").orElseThrow();
    Assertions.assertThat(TEXT_ATTRIBUTE_COMPOSED).isEqualTo(wahl.getName());
    Assertions.assertThat(wahl.getName()).hasSize(TEXT_ATTRIBUTE_COMPOSED.length());
  }

  private List<WahlDTO> createControllerListOfWahlDTO(Wahltag searchingForWahltag) {
    val wahl1 =
        new de.muenchen.oss.wahllokalsystem.basisdatenservice.rest.wahlen.WahlDTO(
            "wahlID1",
            TEXT_ATTRIBUTE_DECOMPOSED,
            3L,
            1L,
            searchingForWahltag.getWahltag(),
            WahlartDTO.BAW,
            new FarbeDTO(1, 1, 1),
            "1",
            "B");

    return Stream.of(wahl1)
        .filter(wahl -> (wahl.wahltag().equals(searchingForWahltag.getWahltag())))
        .collect(Collectors.toList());
  }
}
