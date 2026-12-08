package de.muenchen.oss.wahllokalsystem.basisdatenservice.configuration;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import de.muenchen.oss.wahllokalsystem.wls.common.exception.FachlicheWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.security.OAuth2TokenInterceptor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

class ClientConfigurationTest {

  @Nested
  class RestClientConfiguration {

    @AfterEach
    void teardown() {
      SecurityContextHolder.clearContext();
    }

    @Test
    void should_returnResponse_when_requestSucceeds() {
      var builder = RestClient.builder();
      var server = MockRestServiceServer.bindTo(builder).build();
      var configuration = new ClientConfiguration();
      var client =
          configuration.restClient(
              builder,
              configuration.wlsResponseErrorHandler(JsonMapper.builder().build()),
              new OAuth2TokenInterceptor());
      server.expect(requestTo("/test")).andRespond(withSuccess("ok", MediaType.TEXT_PLAIN));

      Assertions.assertThat(client.get().uri("/test").retrieve().body(String.class))
          .isEqualTo("ok");
      server.verify();
    }

    @Test
    void should_throwWlsException_when_serverReturnsWlsError() {
      var builder = RestClient.builder();
      var server = MockRestServiceServer.bindTo(builder).build();
      var configuration = new ClientConfiguration();
      var client =
          configuration.restClient(
              builder,
              configuration.wlsResponseErrorHandler(JsonMapper.builder().build()),
              new OAuth2TokenInterceptor());
      server
          .expect(requestTo("/test"))
          .andRespond(
              withBadRequest()
                  .contentType(MediaType.APPLICATION_JSON)
                  .body(
                      "{\"category\":\"F\",\"code\":\"123\",\"service\":\"EAI\",\"message\":\"error\"}"));

      Assertions.assertThatThrownBy(() -> client.get().uri("/test").retrieve().body(String.class))
          .isInstanceOf(FachlicheWlsException.class)
          .hasMessage("error");
      server.verify();
    }

    @Test
    void should_forwardBearerToken_when_userHasTokenCredentials() {
      var builder = RestClient.builder();
      var server = MockRestServiceServer.bindTo(builder).build();
      var configuration = new ClientConfiguration();
      var client =
          configuration.restClient(
              builder,
              configuration.wlsResponseErrorHandler(JsonMapper.builder().build()),
              new OAuth2TokenInterceptor());
      var jwt = Jwt.withTokenValue("test-token").header("alg", "none").claim("sub", "user").build();
      SecurityContextHolder.getContext()
          .setAuthentication(new TestingAuthenticationToken("user", jwt));
      server
          .expect(requestTo("/test"))
          .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
          .andRespond(withSuccess());

      client.get().uri("/test").retrieve().toBodilessEntity();
      server.verify();
    }
  }
}
