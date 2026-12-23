package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.status;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.FachlicheWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class StatusValidator {

  private final ExceptionFactory exceptionFactory;

  public void validBezirkUndWahlIdOrThrow(
      final BezirkUndWahlID bezirkUndWahlId, final FachlicheWlsException exceptionOnInvalid)
      throws FachlicheWlsException {
    if (bezirkUndWahlId == null
        || !StringUtils.hasText(bezirkUndWahlId.getWahlID())
        || !StringUtils.hasText(bezirkUndWahlId.getWahlbezirkID())) {
      throw exceptionOnInvalid;
    }
  }

  public void validStatusOrThrow(final StatusModel status) {
    if (status == null) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.POST_STATUS_PARAMETER_UNVOLLSTAENDIG);
    }
  }
}
