package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.status;

import static de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.status.StatusRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.status.sender.AbstractStatusMonitoringSender;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatusService {

  private final StatusRepository statusRepository;
  private final StatusModelMapper statusModelMapper;
  private final StatusValidator statusValidator;
  private final ExceptionFactory exceptionFactory;
  private final List<AbstractStatusMonitoringSender> monitoringSender;

  @PreAuthorize(
      AUTHORITY_WLS_WAHLVORSTAND
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#param?.getWahlbezirkID(), authentication)")
  public Optional<StatusModel> getStatus(@P("param") final BezirkUndWahlID id) {
    log.info("#getStatus");

    statusValidator.validBezirkUndWahlIdOrThrow(
        id,
        exceptionFactory.createFachlicheWlsException(
            ExceptionConstants.GET_STATUS_PARAMETER_UNVOLLSTAENDIG));

    val statusFromRepo = statusRepository.findById(id);
    return statusFromRepo.map(statusModelMapper::toModel);
  }

  @PreAuthorize(
      AUTHORITY_WLS_WAHLVORSTAND
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#param?.getWahlbezirkID(), authentication)")
  public void setStatus(@P("param") final BezirkUndWahlID id, final StatusModel status) {
    log.info("#postStatus");

    statusValidator.validBezirkUndWahlIdOrThrow(
        id,
        exceptionFactory.createFachlicheWlsException(
            ExceptionConstants.POST_STATUS_PARAMETER_UNVOLLSTAENDIG));
    statusValidator.validStatusOrThrow(status);

    val lastStatus = statusRepository.findById(id).map(statusModelMapper::toModel);
    monitoringSender.forEach(sender -> sender.submitStatus(id, status, lastStatus.orElse(null)));

    try {
      statusRepository.save(statusModelMapper.toEntity(status));
    } catch (Exception e) {
      log.warn("#postStatus unsaveable:", e);
      throw exceptionFactory.createTechnischeWlsException(ExceptionConstants.STATUS_UNSAVEABLE);
    }
  }
}
