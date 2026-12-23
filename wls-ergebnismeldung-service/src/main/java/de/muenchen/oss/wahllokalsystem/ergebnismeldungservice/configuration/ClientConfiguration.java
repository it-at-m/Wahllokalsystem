package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.configuration;

import de.muenchen.oss.wahllokalsystem.wls.common.exception.errorhandler.WlsResponseErrorHandler;
import de.muenchen.oss.wahllokalsystem.wls.common.security.OAuth2TokenInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class ClientConfiguration {

  @Bean
  public RestClient restClient(
      final RestClient.Builder builder,
      final WlsResponseErrorHandler wlsResponseErrorHandler,
      final OAuth2TokenInterceptor oAuth2TokenInterceptor) {

    return builder
        .defaultStatusHandler(HttpStatusCode::isError, wlsResponseErrorHandler)
        .requestInterceptor(oAuth2TokenInterceptor)
        .build();
  }

  @Bean
  public WlsResponseErrorHandler wlsResponseErrorHandler(final ObjectMapper objectMapper) {
    return new WlsResponseErrorHandler(objectMapper);
  }
}
