package de.muenchen.oss.wahllokalsystem.vorfaelleundvorkommnisseservice.utils;

import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;

public class SecurityTestUtils {

  public static Stream<Named<Runnable>> securitySetupsWithoutRequiredAuthority() {
    return Stream.of(
        Named.of("no Authority", SecurityUtils::runWith),
        Named.of("wrong Authority", () -> SecurityUtils.runWith("SOME_AUTHORITY")));
  }
}
