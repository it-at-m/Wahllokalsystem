package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.stimmzettelerfassung.status;

import static de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security.AuthorityExpressions.AUTHORITY_ERFASSUNGSTEAM;
import static de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelerfassung.status.ErfassungStatus;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelerfassung.status.StimmzettelerfassungStatus;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelerfassung.status.StimmzettelerfassungStatusRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StimmzettelerfassungService {

  private final StimmzettelerfassungStatusRepository stimmzettelerfassungStatusRepository;
  private final StimmzettelerfassungValidator stimmzettelerfassungValidator;
  private final ExceptionFactory exceptionFactory;
  private final ErfassungStatusModelMapper erfassungStatusModelMapper;

  @PreAuthorize(
      "("
          + AUTHORITY_WLS_WAHLVORSTAND
          + " OR "
          + AUTHORITY_ERFASSUNGSTEAM
          + ")"
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#bezirkUndWahl.wahlbezirkID, authentication)")
  @Transactional
  public boolean isStimmzettelerfassungAbgeschlossen(
      @P("bezirkUndWahl") final BezirkUndWahlID bezirkUndWahlID) {
    stimmzettelerfassungValidator.validBezirkUndWahlIdOrThrow(
        bezirkUndWahlID,
        exceptionFactory.createFachlicheWlsException(
            ExceptionConstants.IS_STIMMZETTELERFASSUNG_ABGESCHLOSSEN_PARAMETER_UNVOLLSTAENDIG));

    val erfassungsstatus =
        stimmzettelerfassungStatusRepository.findByBezirkUndWahlIDForUpdate(bezirkUndWahlID);
    return erfassungsstatus
        .map(StimmzettelerfassungStatus::isStimmzettelerfassungAbgeschlossen)
        .orElse(false);
  }

  @PreAuthorize(
      AUTHORITY_WLS_WAHLVORSTAND
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#bezirkUndWahl.wahlbezirkID, authentication)")
  public void saveStimmzettelerfassungStatus(
      @P("bezirkUndWahl") final BezirkUndWahlID bezirkUndWahlID,
      final ErfassungStatusModel erfassungStatusModel) {
    stimmzettelerfassungValidator.validBezirkUndWahlIdOrThrow(
        bezirkUndWahlID,
        exceptionFactory.createFachlicheWlsException(
            ExceptionConstants.POST_STIMMZETTELERFASSUNG_STATUS_PARAMETER_UNVOLLSTAENDIG));

    stimmzettelerfassungStatusRepository.save(
        new StimmzettelerfassungStatus(
            bezirkUndWahlID, erfassungStatusModelMapper.toEntity(erfassungStatusModel)));
  }

  @PreAuthorize(
      "("
          + AUTHORITY_WLS_WAHLVORSTAND
          + " OR "
          + AUTHORITY_ERFASSUNGSTEAM
          + ")"
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#bezirkUndWahl.wahlbezirkID, authentication)")
  @Transactional
  public void registerStimmzettelerfassungStart(
      @P("bezirkUndWahl") final BezirkUndWahlID bezirkUndWahlID) {
    val currentStatus =
        stimmzettelerfassungStatusRepository.findByBezirkUndWahlIDForUpdate(bezirkUndWahlID);
    if (currentStatus.isEmpty()
        || !ErfassungStatus.STE_BEARBEITUNG.equals(currentStatus.get().getStatus())) {
      saveStimmzettelerfassungStatus(bezirkUndWahlID, ErfassungStatusModel.STE_BEARBEITUNG);
    }
  }

  @PreAuthorize(
      "("
          + AUTHORITY_WLS_WAHLVORSTAND
          + " OR "
          + AUTHORITY_ERFASSUNGSTEAM
          + ")"
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#bezirkUndWahl.wahlbezirkID, authentication)")
  public Optional<ErfassungStatusModel> getStimmzettelerfassungStatus(
      @P("bezirkUndWahl") final BezirkUndWahlID bezirkUndWahlID) {
    stimmzettelerfassungValidator.validBezirkUndWahlIdOrThrow(
        bezirkUndWahlID,
        exceptionFactory.createFachlicheWlsException(
            ExceptionConstants.GET_STIMMZETTELERFASSUNG_STATUS_PARAMETER_UNVOLLSTAENDIG));

    val optionalStimmzettelerfassungStatus =
        stimmzettelerfassungStatusRepository.findById(bezirkUndWahlID);
    return optionalStimmzettelerfassungStatus
        .map(StimmzettelerfassungStatus::getStatus)
        .map(erfassungStatusModelMapper::toModel);
  }
}
