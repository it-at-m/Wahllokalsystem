/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.wls.common.web;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ForwardedHeaderFilter;

/**
 * This class provides the {@link ForwardedHeaderFilter} to handle the headers of type "Forwarded"
 * and "X-Forwarded-*".
 */
@Configuration
public class ForwardedHeaderConfiguration {

  @Bean
  public FilterRegistrationBean<ForwardedHeaderFilter> forwardedHeaderFilter() {
    final FilterRegistrationBean<ForwardedHeaderFilter> registration =
        new FilterRegistrationBean<>();
    // The legacy constructor also supports mixed Forwarded and X-Forwarded-* headers.
    // The replacement requires choosing one family and would change that behavior.
    registration.setFilter(new ForwardedHeaderFilter());
    registration.addUrlPatterns("/*");
    return registration;
  }
}
