package de.muenchen.oss.wahllokalsystem.basisdatenservice.service.handbuch;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class HandbuchValidator {

  private final ExceptionFactory exceptionFactory;

  public void validHandbuchReferenceOrThrow(final HandbuchReferenceModel handbuchReference) {
    if (handbuchReference == null
        || !StringUtils.hasText(handbuchReference.wahltagID())
        || handbuchReference.wahlbezirksart() == null) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.GETHANDBUCH_PARAMETER_UNVOLLSTAENDIG);
    }
  }

  public void validHandbuchWriteModelOrThrow(final HandbuchWriteModel handbuchWriteModel) {
    if (handbuchWriteModel == null
        || handbuchWriteModel.handbuchReferenceModel() == null
        || !StringUtils.hasText(handbuchWriteModel.handbuchReferenceModel().wahltagID())
        || handbuchWriteModel.handbuchReferenceModel().wahlbezirksart() == null
        || handbuchWriteModel.handbuchData() == null
        || handbuchWriteModel.handbuchData().length == 0) {
      throw exceptionFactory.createFachlicheWlsException(
          ExceptionConstants.POSTHANDBUCH_PARAMETER_UNVOLLSTAENDIG);
    }
  }
}
