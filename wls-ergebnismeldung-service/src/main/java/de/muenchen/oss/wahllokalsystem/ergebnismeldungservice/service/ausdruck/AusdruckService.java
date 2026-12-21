package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.ausdruck;

import static de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.ausdruck.AusdruckRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class AusdruckService {

  private final AusdruckRepository ausdruckRepository;
  private final AusdruckModelMapper ausdruckModelMapper;
  private final ExceptionFactory exceptionFactory;
  private final WahlUndBezirkIDUndDokumentartValidator wahlUndBezirkIDUndDokumentartValidator;
  private final Validator validator;

  @PreAuthorize(
      AUTHORITY_WLS_WAHLVORSTAND
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#wahlbezirkID, authentication)")
  public List<AusdruckReadModel> getAllAusdrucke(
      @NotBlank final String wahlID, @P("wahlbezirkID") @NotBlank final String wahlbezirkID) {
    val ausdrucke = ausdruckRepository.findByWahlIdAndWahlbezirkId(wahlID, wahlbezirkID);

    return ausdrucke.stream().map(ausdruckModelMapper::toModel).toList();
  }

  @PreAuthorize(
      AUTHORITY_WLS_WAHLVORSTAND
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#param?.wahlUndBezirkIDUndDokumentartModel.wahlbezirkID, authentication)")
  public void saveAusdruck(@P("param") @NotNull final AusdruckWriteModel ausdruck) {
    log.debug("Saving printout {}", ausdruck.wahlUndBezirkIDUndDokumentartModel().dokumentart());

    if (!validator.validate(ausdruck).isEmpty()) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.POST_AUSDRUCK_PARAMETER_UNVOLLSTAENDIG);
    }

    ausdruckRepository.save(ausdruckModelMapper.toEntity(ausdruck, Instant.now()));
    log.info("Saved printout: {}", ausdruck);
  }

  @PreAuthorize(
      AUTHORITY_WLS_WAHLVORSTAND
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#param.wahlbezirkID(), authentication)")
  public Optional<AusdruckReadModel> getAusdruck(
      @P("param") @NotNull WahlUndBezirkIDUndDokumentartModel idModel) {
    log.debug("Loading printout {}", idModel.dokumentart());

    val id = ausdruckModelMapper.toEntity(idModel);

    wahlUndBezirkIDUndDokumentartValidator.validWahlUndBezirkIDUndDokumentartOrThrow(
        id,
        exceptionFactory.createFachlicheWlsException(
            ExceptionConstants.GET_AUSDRUCK_PARAMETER_UNVOLLSTAENDIG));

    val result = ausdruckRepository.findById(id);

    if (result.isEmpty()) {
      log.info("Printout not found for: {}", idModel);
    }

    return result.map(ausdruckModelMapper::toModel);
  }
}
