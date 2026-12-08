package de.muenchen.oss.wahllokalsystem.authservice.configuration;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import de.muenchen.oss.wahllokalsystem.wls.common.exception.errorhandler.WlsResponseErrorHandler;
import de.muenchen.oss.wahllokalsystem.wls.common.security.OAuth2TokenInterceptor;
import java.util.List;

import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

class ClientConfigurationTest {

  private final ClientConfiguration unitUnderTest = new ClientConfiguration();

  @AfterEach
  void teardown() {
    SecurityContextHolder.clearContext();
  }

  @Nested
  class RestClientConfiguration {

    @Test
    void should_sendBearerToken_when_authenticationContainsToken() {
      val builder = RestClient.builder();
      val server = MockRestServiceServer.bindTo(builder).build();
      val client =
          unitUnderTest.restClient(
              builder, Mockito.mock(WlsResponseErrorHandler.class), new OAuth2TokenInterceptor());
      val token =
          new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "test-token", null, null);
      SecurityContextHolder.getContext()
          .setAuthentication(
              UsernamePasswordAuthenticationToken.authenticated("user", token, List.of()));
      server
          .expect(requestTo("http://example.test/resource"))
          .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
          .andRespond(withSuccess());

      client.get().uri("http://example.test/resource").retrieve().toBodilessEntity();

      server.verify();
    }

    @Test
    void should_invokeConfiguredErrorHandler_when_responseIsAnError() {
      val builder = RestClient.builder();
      val server = MockRestServiceServer.bindTo(builder).build();
      val errorHandler = Mockito.mock(WlsResponseErrorHandler.class);
      val client = unitUnderTest.restClient(builder, errorHandler, new OAuth2TokenInterceptor());
      val expected = new IllegalStateException("error handled");
      Mockito.doThrow(expected).when(errorHandler).handle(Mockito.any(), Mockito.any());
      server.expect(requestTo("http://example.test/resource")).andRespond(withBadRequest());

      Assertions.assertThatThrownBy(
              () -> client.get().uri("http://example.test/resource").retrieve().toBodilessEntity())
          .isSameAs(expected);
      Mockito.verify(errorHandler).handle(Mockito.any(), Mockito.any());
      server.verify();
    }
  }

  @Nested
  class ErrorHandlerConfiguration {

    @Test
    void should_useProvidedMapper_when_creatingErrorHandler() {
      val mapper = Mockito.mock(ObjectMapper.class);

      Assertions.assertThat(unitUnderTest.wlsResponseErrorHandler(mapper).getMapper())
          .isSameAs(mapper);
    }
  }
}
