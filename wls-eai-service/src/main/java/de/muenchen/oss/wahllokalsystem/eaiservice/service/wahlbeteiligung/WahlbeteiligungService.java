package de.muenchen.oss.wahllokalsystem.eaiservice.service.wahlbeteiligung;

import static de.muenchen.oss.wahllokalsystem.wls.common.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.eaiservice.domain.wahlbeteiligung.WahlbeteiligungRepository;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.wahlbeteiligung.dto.WahlbeteiligungsMeldungDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class WahlbeteiligungService {

  private final WahlbeteiligungRepository wahlbeteiligungRepository;

  private final WahlbeteiligungMapper wahlbeteiligungMapper;

  private final WahlbeteiligungValidator wahlbeteiligungValidator;

  @PreAuthorize(AUTHORITY_WLS_WAHLVORSTAND)
  public void saveWahlbeteiligung(
      @P("wahlbeteiligungToSet") final WahlbeteiligungsMeldungDTO wahlbeteiligungToSet) {
    log.debug("#saveWahlbeteiligung");

    wahlbeteiligungValidator.validDTOToSetOrThrow(wahlbeteiligungToSet);

    wahlbeteiligungRepository.save(wahlbeteiligungMapper.toEntity(wahlbeteiligungToSet));
  }
}
