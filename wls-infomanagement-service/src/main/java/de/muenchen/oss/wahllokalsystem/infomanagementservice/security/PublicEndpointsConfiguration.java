package de.muenchen.oss.wahllokalsystem.infomanagementservice.security;

import de.muenchen.oss.wahllokalsystem.wls.common.security.configuration.AdditionalPublicEndpoints;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration(proxyBeanMethods = false)
public class PublicEndpointsConfiguration {

  @Bean
  AdditionalPublicEndpoints konfigurationPublicEndpoints() {
    return new AdditionalPublicEndpoints(
        List.of(
            PathPatternRequestMatcher.withDefaults()
                .matcher("/businessActions/konfigurationUnauthorized/**")));
  }
}
