package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.referendumvorlagen;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class ReferendumvorlagenValidator {

  private final ExceptionFactory exceptionFactory;

  public void validReferumvorlageReferenceModelOrThrow(
      final ReferendumvorlagenReferenceModel referendumvorlagenReferenceModel) {
    if (referendumvorlagenReferenceModel == null
        || !StringUtils.hasLength(referendumvorlagenReferenceModel.wahlID())
        || !StringUtils.hasLength(referendumvorlagenReferenceModel.wahlbezirkID())) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.GETREFERENDUMVORLAGEN_PARAMETER_UNVOLLSTAENDIG);
    }
  }
}
