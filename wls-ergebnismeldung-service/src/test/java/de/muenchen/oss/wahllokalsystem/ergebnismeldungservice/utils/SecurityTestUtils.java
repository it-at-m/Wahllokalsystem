package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.utils;

import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SecurityTestUtils {

  public static Stream<String> authoritiesWithAccess() {
    return Stream.of(Authorities.WLS_WAHLVORSTAND, Authorities.ERFASSUNGSTEAM);
  }
}
