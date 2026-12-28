package de.muenchen.oss.wahllokalsystem.vorfaelleundvorkommnisseservice.service.ereignis;

import de.muenchen.oss.wahllokalsystem.vorfaelleundvorkommnisseservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
@Slf4j
public class EreignisValidator {

  private final ExceptionFactory exceptionFactory;

  public void validWahlbezirkIDOrThrow(final String wahlbezirkID) {
    if (!StringUtils.hasText(wahlbezirkID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.GETEREIGNIS_SUCHKRITERIEN_UNVOLLSTAENDIG);
    }
  }

  public void validEreignisAndWahlbezirkIDOrThrow(final EreignisseModel ereignis) {
    if (ereignis == null || !StringUtils.hasText(ereignis.wahlbezirkID())) {
      log.warn("#postEreignis: Parameter unvollständig");
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.POSTEREIGNIS_PARAMS_UNVOLLSTAENDIG);
    }
  }
}
