package de.muenchen.oss.wahllokalsystem.authservice.configuration;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.errorhandler.WlsResponseErrorHandler;
import de.muenchen.oss.wahllokalsystem.wls.common.security.OAuth2TokenInterceptor;
import org.openapitools.jackson.nullable.JsonNullableModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfiguration {

  @Bean
  public ObjectMapper legacyObjectMapper() {
    return new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .registerModule(new JsonNullableModule())
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
  }

  @Bean
  public RestClient restClient(
      final RestClient.Builder builder,
      final WlsResponseErrorHandler wlsResponseErrorHandler,
      final OAuth2TokenInterceptor oAuth2TokenInterceptor,
      final ObjectMapper objectMapper) {

    return builder
        .messageConverters(
            converters -> converters.add(0, new MappingJackson2HttpMessageConverter(objectMapper)))
        .defaultStatusHandler(
            status -> status.isError(),
            (request, response) -> wlsResponseErrorHandler.handleError(response))
        .requestInterceptor(oAuth2TokenInterceptor)
        .build();
  }

  @Bean
  public WlsResponseErrorHandler wlsResponseErrorHandler(final ObjectMapper objectMapper) {
    return new WlsResponseErrorHandler(objectMapper);
  }
}
