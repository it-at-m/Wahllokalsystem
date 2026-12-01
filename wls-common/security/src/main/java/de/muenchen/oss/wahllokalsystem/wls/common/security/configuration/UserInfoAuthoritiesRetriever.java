/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Ticker;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.Cache.ValueWrapper;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestClient;

/**
 * Retriever, der einen OIDC /userinfo Endpoint aufruft (mit JWT Bearer Auth) und dort die
 * enthaltenen "Authorities" extrahiert.
 */
@Slf4j
public class UserInfoAuthoritiesRetriever {

  private static final String NAME_AUTHENTICATION_CACHE = "authentication_cache";
  private static final int AUTHENTICATION_CACHE_ENTRY_SECONDS_TO_EXPIRE = 60;

  private static final String CLAIM_AUTHORITIES = "authorities";

  private final String userInfoUri;
  private final RestClient restClient;
  private final Cache cache;

  /**
   * Erzeugt eine neue Instanz.
   *
   * @param userInfoUri userinfo Endpoint URI
   * @param restClientBuilder ein {@link RestClient.Builder}
   */
  public UserInfoAuthoritiesRetriever(String userInfoUri, RestClient.Builder restClientBuilder) {
    this.userInfoUri = userInfoUri;
    this.restClient = restClientBuilder.build();
    this.cache =
        new CaffeineCache(
            NAME_AUTHENTICATION_CACHE,
            Caffeine.newBuilder()
                .expireAfterWrite(AUTHENTICATION_CACHE_ENTRY_SECONDS_TO_EXPIRE, TimeUnit.SECONDS)
                .ticker(Ticker.systemTicker())
                .build());
  }

  /**
   * Ruft den /userinfo Endpoint und extrahiert {@link GrantedAuthority}s aus dem "authorities"
   * Claim.
   *
   * @param jwt der JWT
   * @return die {@link GrantedAuthority}s gem. Claim "authorities" des /userinfo Endpoints
   */
  public Collection<SimpleGrantedAuthority> loadAuthorities(Jwt jwt) {
    String subject = jwt.getSubject();
    if (subject == null) {
      throw new InvalidBearerTokenException("JWT subject must not be null");
    }
    ValueWrapper valueWrapper = this.cache.get(subject);
    if (valueWrapper != null) {
      // value present in cache
      @SuppressWarnings("unchecked")
      Collection<SimpleGrantedAuthority> authorities =
          (Collection<SimpleGrantedAuthority>) valueWrapper.get();
      log.debug("Resolved authorities (from cache): {}", authorities);
      return authorities;
    }

    log.debug("Fetching user-info for token subject: {}", subject);
    Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
    try {
      Map<?, ?> map =
          restClient
              .get()
              .uri(this.userInfoUri)
              .headers(headers -> headers.setBearerAuth(jwt.getTokenValue()))
              .retrieve()
              .body(Map.class);

      log.debug("Response from user-info Endpoint: {}", map);
      if (Objects.requireNonNull(map, "User-info response must not be null")
          .containsKey(CLAIM_AUTHORITIES)) {
        authorities = asAuthorities(map.get(CLAIM_AUTHORITIES));
      }
      log.debug("Resolved Authorities (from /userinfo Endpoint): {}", authorities);
      // store
      this.cache.put(subject, authorities);
    } catch (Exception e) {
      log.error(
          "Could not fetch user details from {} - user is granted NO authorities",
          this.userInfoUri,
          e);
    }

    return authorities;
  }

  private static List<SimpleGrantedAuthority> asAuthorities(Object object) {
    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
    if (object instanceof Collection<?> collectionWithAuthorities) {
      object = collectionWithAuthorities.toArray(new Object[0]);
    }
    if (ObjectUtils.isArray(object)) {
      authorities.addAll(
          Stream.of(((Object[]) object))
              .map(Object::toString)
              .map(SimpleGrantedAuthority::new)
              .toList());
    }
    return authorities;
  }
}
