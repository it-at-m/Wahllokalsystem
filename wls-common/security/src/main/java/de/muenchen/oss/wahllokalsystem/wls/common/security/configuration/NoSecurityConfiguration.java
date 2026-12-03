/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import de.muenchen.oss.wahllokalsystem.wls.common.security.Profiles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/** Local no-security configuration, activated by an explicit import. */
@Profile(Profiles.NO_SECURITY)
@EnableWebSecurity
public class NoSecurityConfiguration {

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) {
    // @formatter:off
    http.headers(
            customizer -> customizer.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
        .authorizeHttpRequests(
            requests ->
                requests
                    .requestMatchers(PathPatternRequestMatcher.withDefaults().matcher("/**"))
                    .permitAll()
                    .anyRequest()
                    .permitAll())
        .csrf(AbstractHttpConfigurer::disable);
    // @formatter:on
    return http.build();
  }
}
