package de.muenchen.oss.wahllokalsystem.authservice.security;

import de.muenchen.oss.wahllokalsystem.authservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

@RequiredArgsConstructor
@Slf4j
public class WlsUserTokenCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {

  private final UserService userService;

  @Override
  public void customize(JwtEncodingContext context) {
    if (OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
      val principal = context.getPrincipal();
      if (principal == null) {
        throw new IllegalStateException("Cannot customize an access token without a principal");
      }
      val username = principal.getName();
      val user = userService.getUser(username);
      if (user.isPresent()) {
        context
            .getClaims()
            .claims(
                claims -> {
                  val wahlbezirksArt = user.get().wahlbezirksArt();
                  if (wahlbezirksArt != null) {
                    claims.put("wahlbezirksArt", wahlbezirksArt.name());
                  }
                  claims.put("wahlbezirkID", user.get().wahlbezirkID());
                  claims.put("wahlbezirkid_wahlnummer", user.get().wbid_wahlnummer());
                  claims.put("teamID", user.get().teamID());
                });
      } else {
        log.warn("no user found with {}", username);
      }
    }
  }
}
