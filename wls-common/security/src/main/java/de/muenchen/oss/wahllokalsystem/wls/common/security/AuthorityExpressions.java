package de.muenchen.oss.wahllokalsystem.wls.common.security;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AuthorityExpressions {

  public static final String AUTHORITY_WLS_WAHLVORSTAND = "hasAuthority('WLS_WAHLVORSTAND')";
  public static final String AUTHORITY_ERFASSUNGSTEAM = "hasAuthority('ERFASSUNGSTEAM')";
  public static final String AUTHORITY_ADMIN = "hasAuthority('ROLE_ADMIN_ADMIN')";
}
