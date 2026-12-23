package de.muenchen.oss.wahllokalsystem.wahlvorstandservice.service.wahlvorstand;

import de.muenchen.oss.wahllokalsystem.wahlvorstandservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class WahlvorstandValidator {
  private final ExceptionFactory exceptionFactory;

  public void validWahlbezirkIDOrThrow(final String wahlbezirkID) {
    if (!StringUtils.hasText(wahlbezirkID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.GETWAHLVORSTAND_PARAMETER_UNVOLLSTAENDIG);
    }
  }

  public void validWahlvorstandOrThrow(final WahlvorstandModel wahlvorstand) {
    if (wahlvorstand == null || !StringUtils.hasText(wahlvorstand.wahlbezirkID())) {
      log.warn("#postEreignis: Parameter unvollständig");
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.POSTWAHLVORSTAND_PARAMETER_UNVOLLSTAENDIG);
    }
  }
}
