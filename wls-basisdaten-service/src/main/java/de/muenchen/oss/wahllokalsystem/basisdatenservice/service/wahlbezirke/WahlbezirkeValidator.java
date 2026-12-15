package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.wahlbezirke;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class WahlbezirkeValidator {

  private final ExceptionFactory exceptionFactory;

  public void validWahltagIDParamOrThrow(final String wahltagID) {
    if (!StringUtils.hasText(wahltagID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.CODE_GETWAHLBEZIRKE_PARAMETER_UNVOLLSTAENDIG);
    }
  }
}
