/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import java.util.List;
import org.springframework.security.web.util.matcher.RequestMatcher;

/** Additional request matchers that a service explicitly allows without authentication. */
public record AdditionalPublicEndpoints(List<RequestMatcher> requestMatchers) {

  public AdditionalPublicEndpoints {
    requestMatchers = List.copyOf(requestMatchers);
  }
}
