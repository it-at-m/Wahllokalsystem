package de.muenchen.oss.wahllokalsystem.vorfaelleundvorkommnisseservice.utils;

import de.muenchen.oss.wahllokalsystem.wls.common.testing.SecurityUtils;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.junit.jupiter.params.provider.Arguments;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecurityTestUtils {

  public static Stream<Arguments> getAuthoritiesVariations() {
    return SecurityUtils.buildArgumentsForMissingAuthoritiesVariations(
        new String[] {Authorities.WLS_WAHLVORSTAND});
  }
}
