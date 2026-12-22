package de.muenchen.oss.wahllokalsystem.vorfaelleundvorkommnisseservice.utils;

import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.util.stream.Stream;

public class SecurityTestUtils {

  public static Stream<Runnable> securitySetupsWithoutRequiredAuthority() {
    return Stream.of(SecurityUtils::runWith, () -> SecurityUtils.runWith("SOME_AUTHORITY"));
  }
}
