package de.muenchen.oss.wahllokalsystem.eaiservice.service.ergebnismeldung;

import static de.muenchen.oss.wahllokalsystem.wls.common.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.eaiservice.domain.ergebnismeldung.Ergebnismeldung;
import de.muenchen.oss.wahllokalsystem.eaiservice.domain.ergebnismeldung.ErgebnismeldungRepository;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.ergebnismeldung.dto.ErgebnismeldungDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ErgebnismeldungService {

  private final ErgebnismeldungRepository ergebnismeldungRepository;

  private final ErgebnismeldungMapper ergebnismeldungMapper;

  private final ErgebnismeldungValidator ergebnismeldungValidator;

  @PreAuthorize(AUTHORITY_WLS_WAHLVORSTAND)
  public void saveErgebnismeldung(
      @P("ergebnismeldungToSet") final ErgebnismeldungDTO ergebnismeldungToSet) {
    log.debug("#saveErgebnismeldung");

    ergebnismeldungValidator.validDTOToSetOrThrow(ergebnismeldungToSet);
    Ergebnismeldung ergebnismeldung = ergebnismeldungMapper.toEntity(ergebnismeldungToSet);

    ergebnismeldungRepository.save(ergebnismeldung);
  }
}
