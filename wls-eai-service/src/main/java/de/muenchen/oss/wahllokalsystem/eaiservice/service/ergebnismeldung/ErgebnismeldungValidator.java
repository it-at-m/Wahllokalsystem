package de.muenchen.oss.wahllokalsystem.eaiservice.service.ergebnismeldung;

import de.muenchen.oss.wahllokalsystem.eaiservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.ergebnismeldung.dto.ErgebnismeldungDTO;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class ErgebnismeldungValidator {

  private final ExceptionFactory exceptionFactory;

  public void validDTOToSetOrThrow(ErgebnismeldungDTO ergebnismeldungToSet) {
    if (ergebnismeldungToSet == null) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.DATENALLGEMEIN_PARAMETER_FEHLEN);
    }

    if (!StringUtils.hasText(ergebnismeldungToSet.wahlbezirkID())) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEWAHLERGEBNISMELDUNG_WAHLBEZIRKID_FEHLT);
    }

    if (!StringUtils.hasText(ergebnismeldungToSet.wahlID())) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEWAHLERGEBNISMELDUNG_WAHLID_FEHLT);
    }
  }
}
