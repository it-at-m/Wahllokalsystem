package de.muenchen.oss.wahllokalsystem.eaiservice.service.wahlvorstand;

import de.muenchen.oss.wahllokalsystem.eaiservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.wahlvorstand.dto.WahlvorstandsaktualisierungDTO;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class WahlvorstandValidator {

  private final ExceptionFactory exceptionFactory;

  public void validateWahlbezirkIDOrThrow(final String wahlbezirkID) {
    if (!StringUtils.hasText(wahlbezirkID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.LOADWAHLVORSTAND_SUCHKRITERIEN_UNVOLLSTAENDIG);
    }
  }

  public void validateSaveAnwesenheitDataOrThrow(
      final WahlvorstandsaktualisierungDTO saveAnwesenheitData) {
    if (saveAnwesenheitData == null) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.DATENALLGEMEIN_PARAMETER_FEHLEN);
    }

    if (!StringUtils.hasText(saveAnwesenheitData.wahlbezirkID())) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEANWESENHEIT_BEZIRKID_FEHLT);
    }

    if (saveAnwesenheitData.anwesenheitBeginn() == null) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEANWESENHEIT_ANWESENHEITBEGINN_FEHLT);
    }

    if (saveAnwesenheitData.mitglieder() != null
        && saveAnwesenheitData.mitglieder().stream()
            .anyMatch(mitglied -> !StringUtils.hasText(mitglied.identifikator()))) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEANWESENHEIT_IDENTIFIKATOR_FEHLT);
    }
  }
}
