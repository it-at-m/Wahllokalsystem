package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security;

public final class AuthorityExpressions {

  public static final String AUTHORITY_WLS_WAHLVORSTAND = "hasAuthority('WLS_WAHLVORSTAND')";
  public static final String AUTHORITY_ERFASSUNGSTEAM = "hasAuthority('ERFASSUNGSTEAM')";
  public static final String AUTHORITY_ADMIN = "hasAuthority('ROLE_ADMIN_ADMIN')";
}
