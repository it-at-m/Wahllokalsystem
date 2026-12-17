package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.kopfdaten;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class KopfdatenValidator {

  private final ExceptionFactory exceptionFactory;

  public void validWahlIdUndWahlbezirkIDOrThrow(final BezirkUndWahlID bezirkUndWahlID) {
    if (bezirkUndWahlID == null
        || !StringUtils.hasText(bezirkUndWahlID.getWahlID())
        || !StringUtils.hasText(bezirkUndWahlID.getWahlbezirkID())) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.GETKOPFDATEN_PARAMETER_UNVOLLSTAENDIG);
    }
  }
}
