/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import de.muenchen.oss.wahllokalsystem.wls.common.security.Profiles;
import de.muenchen.oss.wahllokalsystem.wls.common.security.filter.UserMdcFilter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.autoconfigure.RestClientAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.client.RestClient;

/** Common resource-server security configuration, activated by an explicit import. */
@Profile(Profiles.NOT + Profiles.NO_SECURITY)
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@Import(RestClientAutoConfiguration.class)
public class SecurityConfiguration {

  @Value("${security.oauth2.resource.user-info-uri}")
  private String userInfoUri;

  @Bean
  public SecurityFilterChain filterChain(
      HttpSecurity http,
      UserMdcFilter userMdcFilter,
      RestClient.Builder restClientBuilder,
      ObjectProvider<AdditionalPublicEndpoints> additionalPublicEndpoints) {
    RequestMatcher[] additionalMatchers =
        additionalPublicEndpoints
            .orderedStream()
            .flatMap(endpoints -> endpoints.requestMatchers().stream())
            .toArray(RequestMatcher[]::new);
    http.authorizeHttpRequests(
            (requests) -> {
              requests
                  .requestMatchers(
                      // allow access to /actuator/info
                      PathPatternRequestMatcher.withDefaults().matcher("/actuator/info"),
                      // allow access to /actuator/health for OpenShift Health Check
                      PathPatternRequestMatcher.withDefaults().matcher("/actuator/health"),
                      // allow access to /actuator/health/liveness for OpenShift Liveness Check
                      PathPatternRequestMatcher.withDefaults().matcher("/actuator/health/liveness"),
                      // allow access to /actuator/health/readiness for OpenShift Readiness Check
                      PathPatternRequestMatcher.withDefaults()
                          .matcher("/actuator/health/readiness"),
                      // allow access to /actuator/metrics for Prometheus monitoring in OpenShift
                      PathPatternRequestMatcher.withDefaults().matcher("/actuator/metrics"),
                      PathPatternRequestMatcher.withDefaults().matcher("/v3/api-docs/**"),
                      PathPatternRequestMatcher.withDefaults().matcher("/webjars/swagger-ui/**"))
                  .permitAll();
              if (additionalMatchers.length > 0) {
                requests.requestMatchers(additionalMatchers).permitAll();
              }
            })
        .authorizeHttpRequests((requests) -> requests.requestMatchers("/**").authenticated())
        .oauth2ResourceServer(
            httpSecurityOAuth2ResourceServerConfigurer ->
                httpSecurityOAuth2ResourceServerConfigurer.jwt(
                    jwtConfigurer ->
                        jwtConfigurer.jwtAuthenticationConverter(
                            new JwtUserInfoAuthenticationConverter(
                                new UserInfoAuthoritiesRetriever(
                                    userInfoUri, restClientBuilder)))));

    http.addFilterAfter(userMdcFilter, BearerTokenAuthenticationFilter.class);

    return http.build();
  }
}
