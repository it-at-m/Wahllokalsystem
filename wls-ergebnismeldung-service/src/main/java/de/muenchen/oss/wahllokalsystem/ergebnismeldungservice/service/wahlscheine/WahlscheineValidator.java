package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.wahlscheine;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.FachlicheWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class WahlscheineValidator {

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

  public void validWahlscheineOrThrow(final WahlscheineModel wahlscheineModel) {
    if (wahlscheineModel == null) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.POST_WAHLSCHEINE_PARAMETER_UNVOLLSTAENDIG);
    }
  }
}
