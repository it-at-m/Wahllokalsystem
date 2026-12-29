package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.kopfdaten;

import static de.muenchen.oss.wahllokalsystem.wls.common.security.AuthorityExpressions.AUTHORITY_ERFASSUNGSTEAM;
import static de.muenchen.oss.wahllokalsystem.wls.common.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.kopfdaten.KopfdatenRepository;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.service.common.WahltagWithNummerModel;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class KopfdatenService {

  private final KopfdatenValidator kopfdatenValidator;
  private final KonfigurierterWahltagClient konfigurierterWahltagClient;
  private final WahldatenClient wahldatenClient;
  private final KopfdatenRepository kopfdatenRepository;
  private final KopfdatenModelMapper kopfdatenModelMapper;
  private final KopfdatenMapper kopfDataInitializer;

  @PreAuthorize(
      "("
          + AUTHORITY_WLS_WAHLVORSTAND
          + " or "
          + AUTHORITY_ERFASSUNGSTEAM
          + ")"
          + "and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#bezirkUndWahl.wahlbezirkID, authentication)")
  @Transactional
  public KopfdatenModel getKopfdaten(@P("bezirkUndWahl") BezirkUndWahlID bezirkUndWahlID) {
    final KopfdatenModel kopfdatenModel;

    kopfdatenValidator.validWahlIdUndWahlbezirkIDOrThrow(bezirkUndWahlID);

    val kopfdaten = kopfdatenRepository.findById(bezirkUndWahlID);

    if (kopfdaten.isPresent()) {
      kopfdatenModel = kopfdatenModelMapper.toModel(kopfdaten.get());
    } else {
      log.error(
          "#getKopfdaten: Für Wahlbezirk {} mit WahlID {} waren keine Kopfdaten in der Datenbank",
          bezirkUndWahlID.getWahlbezirkID(),
          bezirkUndWahlID.getWahlID());
      KonfigurierterWahltagModel konfigurierterWahltagModel =
          konfigurierterWahltagClient.getKonfigurierterWahltag();
      BasisdatenModel basisdatenModel =
          wahldatenClient.loadBasisdaten(
              new WahltagWithNummerModel(
                  konfigurierterWahltagModel.wahltag(), konfigurierterWahltagModel.nummer()));
      kopfdatenModel =
          kopfDataInitializer.initKopfdata(
              bezirkUndWahlID.getWahlID(), bezirkUndWahlID.getWahlbezirkID(), basisdatenModel);
      kopfdatenRepository.save(kopfdatenModelMapper.toEntity(kopfdatenModel));
    }
    return kopfdatenModel;
  }
}
