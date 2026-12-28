package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.ergebnismeldung;

import static org.mockito.ArgumentMatchers.any;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.configuration.Profiles;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.awerte.AWerte;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.awerte.AWerteRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.common.BezirkUndWahlIDStapelart;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.common.Stapelart;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.ergebnisse.Ergebnis;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.ergebnisse.Ergebnisse;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.ergebnisse.ErgebnisseRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.status.Status;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.status.StatusRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmabgabevermerke.BezirkUndWahlIDUndWaehlerverzeichnisnummer;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmabgabevermerke.Stimmabgabevermerke;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmabgabevermerke.StimmabgabevermerkeRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelumschlaege.Stimmzettelumschlaege;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelumschlaege.StimmzettelumschlaegeRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.wahlscheine.Wahlscheine;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.wahlscheine.WahlscheineRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.ausdruck.MeldungsartModel;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.authentication.AuthenticationService;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.common.WahlbezirkArtModel;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.Authorities;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils.Testdaten;
import de.muenchen.oss.wahllokalsystem.wls.common.security.BezirkIDPermissionEvaluator;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE, Profiles.DUMMY_CLIENTS})
class ErgebnismeldungServiceSecurityTest {

  @MockitoBean BezirkIDPermissionEvaluator bezirkIDPermissionEvaluator;

  @MockitoBean AuthenticationService authenticationService;

  @Autowired ErgebnismeldungService unitUnderTest;

  @Autowired StatusRepository statusRepository;

  @Autowired StimmzettelumschlaegeRepository stimmzettelumschlaegeRepository;

  @Autowired AWerteRepository aWerteRepository;

  @Autowired ErgebnisseRepository ergebnisseRepository;

  @Autowired StimmabgabevermerkeRepository stimmabgabevermerkeRepository;

  @Autowired WahlscheineRepository wahlscheineRepository;

  @AfterEach
  void teardown() {
    statusRepository.deleteAll();
    stimmzettelumschlaegeRepository.deleteAll();
    aWerteRepository.deleteAll();
    ergebnisseRepository.deleteAll();
    stimmabgabevermerkeRepository.deleteAll();
    wahlscheineRepository.deleteAll();
  }

  @Nested
  class UpdateSendungszeiten {

    @Nested
    class ForBwbUser {

      private static final WahlbezirkArtModel WAHLBEZIRKART = WahlbezirkArtModel.BWB;

      @Test
      void should_notThrowException_when_allRequiredAuthoritiesAreGiven() {
        val bezirkUndWahlID = new BezirkUndWahlID("wahlID", "wahlbezirkID");

        statusRepository.save(
            new Status(
                bezirkUndWahlID,
                Testdaten.Meldung.createEntity(),
                Testdaten.Meldung.createEntity()));
        stimmzettelumschlaegeRepository.save(
            new Stimmzettelumschlaege(bezirkUndWahlID, LocalDateTime.now(), 0L, 0L));

        Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(any(), any()))
            .thenReturn(true);
        Mockito.when(authenticationService.getWahlbezirkArtOfCurrentAuthenticationOrThrow())
            .thenReturn(WAHLBEZIRKART);

        SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
        Assertions.assertThatNoException()
            .isThrownBy(() -> unitUnderTest.updateSendungszeiten(bezirkUndWahlID));
      }

      @Test
      void should_throwException_when_requiredAuthorityIsMissing() {
        try {
          val bezirkUndWahlID = new BezirkUndWahlID("wahlID", "wahlbezirkID");

          statusRepository.save(
              new Status(
                  bezirkUndWahlID,
                  Testdaten.Meldung.createEntity(),
                  Testdaten.Meldung.createEntity()));
          stimmzettelumschlaegeRepository.save(
              new Stimmzettelumschlaege(bezirkUndWahlID, LocalDateTime.now(), 0L, 0L));

          Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(any(), any()))
              .thenReturn(true);
          Mockito.when(authenticationService.getWahlbezirkArtOfCurrentAuthenticationOrThrow())
              .thenReturn(WAHLBEZIRKART);

          Assertions.assertThatException()
              .isThrownBy(() -> unitUnderTest.updateSendungszeiten(bezirkUndWahlID));
        } finally {
          teardown();
        }
      }
    }

    @Nested
    class ForUwbUser {

      private static final WahlbezirkArtModel WAHLBEZIRKART = WahlbezirkArtModel.UWB;

      @Test
      void should_notThrowException_when_allRequiredAuthoritiesAreGiven() {
        val bezirkUndWahlID = new BezirkUndWahlID("wahlID", "wahlbezirkID");

        statusRepository.save(
            new Status(
                bezirkUndWahlID,
                Testdaten.Meldung.createEntity(),
                Testdaten.Meldung.createEntity()));
        stimmzettelumschlaegeRepository.save(
            new Stimmzettelumschlaege(bezirkUndWahlID, LocalDateTime.now(), 0L, 0L));

        Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(any(), any()))
            .thenReturn(true);
        Mockito.when(authenticationService.getWahlbezirkArtOfCurrentAuthenticationOrThrow())
            .thenReturn(WAHLBEZIRKART);

        SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
        Assertions.assertThatNoException()
            .isThrownBy(() -> unitUnderTest.updateSendungszeiten(bezirkUndWahlID));
      }

      @Test
      void should_throwException_when_requiredAuthorityIsMissing() {
        try {
          val bezirkUndWahlID = new BezirkUndWahlID("wahlID", "wahlbezirkID");

          statusRepository.save(
              new Status(
                  bezirkUndWahlID,
                  Testdaten.Meldung.createEntity(),
                  Testdaten.Meldung.createEntity()));
          stimmzettelumschlaegeRepository.save(
              new Stimmzettelumschlaege(bezirkUndWahlID, LocalDateTime.now(), 0L, 0L));

          Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(any(), any()))
              .thenReturn(true);
          Mockito.when(authenticationService.getWahlbezirkArtOfCurrentAuthenticationOrThrow())
              .thenReturn(WAHLBEZIRKART);

          Assertions.assertThatException()
              .isThrownBy(() -> unitUnderTest.updateSendungszeiten(bezirkUndWahlID));
        } finally {
          teardown();
        }
      }
    }
  }

  @Nested
  class SendErgebnisse {

    @Nested
    class ForBwbUser {

      private static final WahlbezirkArtModel WAHLBEZIRKART = WahlbezirkArtModel.BWB;

      @Test
      void should_throwNoException_when_allRequiredAuthoritiesAreGiven() {
        val bezirkUndWahlID = new BezirkUndWahlID("wahlID", "wahlbezirkID");

        statusRepository.save(
            new Status(
                bezirkUndWahlID,
                Testdaten.Meldung.createEntity(),
                Testdaten.Meldung.createEntity()));
        stimmzettelumschlaegeRepository.save(
            new Stimmzettelumschlaege(bezirkUndWahlID, LocalDateTime.now(), 0L, 0L));

        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_A),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_B_LEER),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_B_UNGEKENNZEICHNET),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_C_GUELTIG),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_C_UNGUELTIG),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));

        wahlscheineRepository.save(new Wahlscheine(bezirkUndWahlID, 0L));

        Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(any(), any()))
            .thenReturn(true);
        Mockito.when(authenticationService.getWahlbezirkArtOfCurrentAuthenticationOrThrow())
            .thenReturn(WAHLBEZIRKART);

        SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
        val sendErgebnisseModel =
            new ErgebnisseToSendCriteriaModel(
                bezirkUndWahlID.getWahlID(),
                bezirkUndWahlID.getWahlbezirkID(),
                0L,
                MeldungsartModel.V1,
                bezirkUndWahlID.getWahlbezirkID());
        Assertions.assertThatNoException()
            .isThrownBy(() -> unitUnderTest.sendErgebnisse(sendErgebnisseModel));
      }

      @Test
      void should_throwException_when_requiredAuthoritiesIsMissing() {
        val bezirkUndWahlID = new BezirkUndWahlID("wahlID", "wahlbezirkID");

        statusRepository.save(
            new Status(
                bezirkUndWahlID,
                Testdaten.Meldung.createEntity(),
                Testdaten.Meldung.createEntity()));
        stimmzettelumschlaegeRepository.save(
            new Stimmzettelumschlaege(bezirkUndWahlID, LocalDateTime.now(), 0L, 0L));

        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_A),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_B_LEER),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_B_UNGEKENNZEICHNET),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_C_GUELTIG),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_C_UNGUELTIG),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));

        wahlscheineRepository.save(new Wahlscheine(bezirkUndWahlID, 0L));

        Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(any(), any()))
            .thenReturn(true);
        Mockito.when(authenticationService.getWahlbezirkArtOfCurrentAuthenticationOrThrow())
            .thenReturn(WAHLBEZIRKART);

        val sendErgebnisseModel =
            new ErgebnisseToSendCriteriaModel(
                bezirkUndWahlID.getWahlID(),
                bezirkUndWahlID.getWahlbezirkID(),
                0L,
                MeldungsartModel.V1,
                bezirkUndWahlID.getWahlbezirkID());
        Assertions.assertThatException()
            .isThrownBy(() -> unitUnderTest.sendErgebnisse(sendErgebnisseModel));
      }
    }

    @Nested
    class ForUwbUser {

      private static final WahlbezirkArtModel WAHLBEZIRKART = WahlbezirkArtModel.UWB;

      @Test
      void should_throwNoException_when_allRequiredAuthoritiesAreGiven() {
        val bezirkUndWahlID = new BezirkUndWahlID("wahlID", "wahlbezirkID");

        statusRepository.save(
            new Status(
                bezirkUndWahlID,
                Testdaten.Meldung.createEntity(),
                Testdaten.Meldung.createEntity()));
        stimmzettelumschlaegeRepository.save(
            new Stimmzettelumschlaege(bezirkUndWahlID, LocalDateTime.now(), 0L, 0L));

        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_A),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_B_LEER),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_B_UNGEKENNZEICHNET),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_C_GUELTIG),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_C_UNGUELTIG),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));

        aWerteRepository.save(new AWerte(bezirkUndWahlID, 0L, 0L));

        val vermerk = Testdaten.Vermerk.createEntity(0L);
        val eingenommeneWahlscheine = Testdaten.EigenommenerWahlschein.createEntity(0L);
        val stimmabgabevermerk =
            new Stimmabgabevermerke(
                new BezirkUndWahlIDUndWaehlerverzeichnisnummer(
                    bezirkUndWahlID.getWahlbezirkID(), bezirkUndWahlID.getWahlID(), 0L),
                Set.of(vermerk),
                Set.of(eingenommeneWahlscheine));
        vermerk.setStimmabgabevermerke(stimmabgabevermerk);
        stimmabgabevermerkeRepository.save(stimmabgabevermerk);

        Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(any(), any()))
            .thenReturn(true);
        Mockito.when(authenticationService.getWahlbezirkArtOfCurrentAuthenticationOrThrow())
            .thenReturn(WAHLBEZIRKART);

        SecurityUtils.runWith(Authorities.WLS_WAHLVORSTAND);
        val sendErgebnisseModel =
            new ErgebnisseToSendCriteriaModel(
                bezirkUndWahlID.getWahlID(),
                bezirkUndWahlID.getWahlbezirkID(),
                0L,
                MeldungsartModel.V1,
                bezirkUndWahlID.getWahlbezirkID());
        Assertions.assertThatNoException()
            .isThrownBy(() -> unitUnderTest.sendErgebnisse(sendErgebnisseModel));
      }

      @Test
      void should_throwException_when_anyRequiredAuthoritiesIsMissing() {
        val bezirkUndWahlID = new BezirkUndWahlID("wahlID", "wahlbezirkID");

        statusRepository.save(
            new Status(
                bezirkUndWahlID,
                Testdaten.Meldung.createEntity(),
                Testdaten.Meldung.createEntity()));
        stimmzettelumschlaegeRepository.save(
            new Stimmzettelumschlaege(bezirkUndWahlID, LocalDateTime.now(), 0L, 0L));

        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_A),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_B_LEER),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_B_UNGEKENNZEICHNET),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_C_GUELTIG),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));
        ergebnisseRepository.save(
            new Ergebnisse(
                new BezirkUndWahlIDStapelart(
                    bezirkUndWahlID.getWahlbezirkID(),
                    bezirkUndWahlID.getWahlID(),
                    Stapelart.EUW_C_UNGUELTIG),
                List.of(new Ergebnis("wahlvorschlagID", "kandidatID", 0L, 0L, 0L))));

        aWerteRepository.save(new AWerte(bezirkUndWahlID, 0L, 0L));

        val vermerk = Testdaten.Vermerk.createEntity(0L);
        val eingenommeneWahlscheine = Testdaten.EigenommenerWahlschein.createEntity(0L);
        val stimmabgabevermerk =
            new Stimmabgabevermerke(
                new BezirkUndWahlIDUndWaehlerverzeichnisnummer(
                    bezirkUndWahlID.getWahlbezirkID(), bezirkUndWahlID.getWahlID(), 0L),
                Set.of(vermerk),
                Set.of(eingenommeneWahlscheine));
        vermerk.setStimmabgabevermerke(stimmabgabevermerk);
        stimmabgabevermerkeRepository.save(stimmabgabevermerk);

        Mockito.when(bezirkIDPermissionEvaluator.tokenUserBezirkIdMatches(any(), any()))
            .thenReturn(true);
        Mockito.when(authenticationService.getWahlbezirkArtOfCurrentAuthenticationOrThrow())
            .thenReturn(WAHLBEZIRKART);

        val sendErgebnisseModel =
            new ErgebnisseToSendCriteriaModel(
                bezirkUndWahlID.getWahlID(),
                bezirkUndWahlID.getWahlbezirkID(),
                0L,
                MeldungsartModel.V1,
                bezirkUndWahlID.getWahlbezirkID());
        Assertions.assertThatException()
            .isThrownBy(() -> unitUnderTest.sendErgebnisse(sendErgebnisseModel));
      }
    }
  }
}
