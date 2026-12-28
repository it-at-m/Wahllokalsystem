package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.stimmzettelerfassung.status;

import de.muenchen.oss.wahllokalsystem.wls.common.exception.FachlicheWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class StimmzettelerfassungValidator {

  public void validBezirkUndWahlIdOrThrow(
      final BezirkUndWahlID bezirkUndWahlId, final FachlicheWlsException exceptionOnInvalid)
      throws FachlicheWlsException {
    if (bezirkUndWahlId == null
        || !StringUtils.hasText(bezirkUndWahlId.getWahlID())
        || !StringUtils.hasText(bezirkUndWahlId.getWahlbezirkID())) {
      throw exceptionOnInvalid;
    }
  }
}
