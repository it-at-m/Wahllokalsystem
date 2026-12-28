package de.muenchen.oss.wahllokalsystem.eaiservice.service.wahllokalZustand;

import static de.muenchen.oss.wahllokalsystem.wls.common.security.AuthorityExpressions.AUTHORITY_ERFASSUNGSTEAM;
import static de.muenchen.oss.wahllokalsystem.wls.common.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.eaiservice.domain.wahllokalzustand.WahllokalZustandRepository;
import de.muenchen.oss.wahllokalsystem.eaiservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.eaiservice.rest.wahllokalzustand.dto.WahllokalZustandDTO;
import de.muenchen.oss.wahllokalsystem.eaiservice.service.IDConverter;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class WahllokalZustandService {

  private final WahllokalZustandValidator wahllokalZustandValidator;
  private final WahllokalZustandMapper wahllokalZustandMapper;
  private final IDConverter idConverter;
  private final WahllokalZustandRepository wahllokalZustandRepository;
  private final ExceptionFactory exceptionFactory;

  @PreAuthorize(AUTHORITY_WLS_WAHLVORSTAND + " or " + AUTHORITY_ERFASSUNGSTEAM)
  public void setWahllokalZustand(final WahllokalZustandDTO wahllokalZustandToSet) {
    wahllokalZustandValidator.validWahllokalZustandOrThrow(wahllokalZustandToSet);
    wahllokalZustandRepository.save(wahllokalZustandMapper.toEntity(wahllokalZustandToSet));
  }

  @PreAuthorize(AUTHORITY_WLS_WAHLVORSTAND + " or " + AUTHORITY_ERFASSUNGSTEAM)
  public void setWahllokalZustandLastSeen(
      final String wahlbezirkID, final String teamID, final LocalDateTime timestamp) {
    if (!StringUtils.hasText(wahlbezirkID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEWAHLLOKALZUSTAND_WAHLBEZIRKID_FEHLT);
    }

    if (!StringUtils.hasText(teamID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEWAHLLOKALZUSTAND_TEAMID_FEHLT);
    }

    if (timestamp == null) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEWAHLLOKALZUSTAND_TIMESTAMP_FEHLT);
    }

    wahllokalZustandRepository.save(
        wahllokalZustandMapper.toEntityWithLastSeen(
            idConverter.convertIDToUUIDOrThrow(wahlbezirkID), teamID, timestamp));
  }

  @PreAuthorize(AUTHORITY_WLS_WAHLVORSTAND + " or " + AUTHORITY_ERFASSUNGSTEAM)
  public void setWahllokalZustandLetzteAbmeldung(
      final String wahlbezirkID, final String teamID, final LocalDateTime timestamp) {
    if (!StringUtils.hasText(wahlbezirkID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEWAHLLOKALZUSTAND_WAHLBEZIRKID_FEHLT);
    }

    if (!StringUtils.hasText(teamID)) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEWAHLLOKALZUSTAND_TEAMID_FEHLT);
    }

    if (timestamp == null) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.SAVEWAHLLOKALZUSTAND_TIMESTAMP_FEHLT);
    }

    wahllokalZustandRepository.save(
        wahllokalZustandMapper.toEntityWithLetzteAbmeldung(
            idConverter.convertIDToUUIDOrThrow(wahlbezirkID), teamID, timestamp));
  }
}
