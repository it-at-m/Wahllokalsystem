package de.muenchen.oss.wahllokalsystem.eaiservice.service.wahlvorschlag;

import de.muenchen.oss.wahllokalsystem.eaiservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class WahlvorschlagValidator {

  private final ExceptionFactory exceptionFactory;

  public void validateWahlbezirkIDOrThrow(final String wahlbezirkID) {
    if (!StringUtils.hasText(wahlbezirkID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.LOADWAHLVORSCHLAEGE_BEZIRKID_FEHLT);
    }
  }

  public void validateWahlIDOrThrow(final String wahlID) {
    if (!StringUtils.hasText(wahlID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.LOADWAHLVORSCHLAEGE_WAHLID_FEHLT);
    }
  }
}
