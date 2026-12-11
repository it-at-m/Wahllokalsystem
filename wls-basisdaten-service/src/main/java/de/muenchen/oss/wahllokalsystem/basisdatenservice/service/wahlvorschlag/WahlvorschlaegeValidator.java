package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.wahlvorschlag;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class WahlvorschlaegeValidator {

  private final ExceptionFactory exceptionFactory;

  public void validWahlIdUndWahlbezirkIDOrThrow(final BezirkUndWahlID bezirkUndWahlID) {
    if (bezirkUndWahlID == null
        || !StringUtils.hasLength(bezirkUndWahlID.getWahlID())
        || !StringUtils.hasLength(bezirkUndWahlID.getWahlbezirkID())) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SUCHKRITERIEN_UNVOLLSTAENDIG);
    }
  }
}
