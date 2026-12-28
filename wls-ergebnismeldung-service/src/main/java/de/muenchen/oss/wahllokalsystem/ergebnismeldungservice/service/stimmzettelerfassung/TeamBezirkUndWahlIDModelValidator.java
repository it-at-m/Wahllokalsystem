package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.stimmzettelerfassung;

import de.muenchen.oss.wahllokalsystem.wls.common.exception.WlsException;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class TeamBezirkUndWahlIDModelValidator {

  public void isValidOrThrow(
      final TeamBezirkUndWahlIDModel id, final Supplier<WlsException> exceptionSupplier) {
    if (id == null
        || !StringUtils.hasText(id.teamID())
        || !StringUtils.hasText(id.wahlbezirkID())
        || !StringUtils.hasText(id.wahlID())) {
      throw exceptionSupplier.get();
    }
  }
}
