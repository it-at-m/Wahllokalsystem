package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;
import java.util.Map;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class UserInfoAuthoritiesRetrieverTest {

  private static final String USER_INFO_URI = "http://localhost:8080/userinfo";
  private static final String TOKEN = "myTokenValue";

  private MockRestServiceServer server;
  private UserInfoAuthoritiesRetriever unitUnderTest;

  @BeforeEach
  void setup() {
    val builder = RestClient.builder();
    server = MockRestServiceServer.bindTo(builder).build();
    unitUnderTest = new UserInfoAuthoritiesRetriever(USER_INFO_URI, builder);
  }

  private Jwt jwt(String subject) {
    return Jwt.withTokenValue(TOKEN).header("alg", "none").subject(subject).build();
  }

  @Nested
  class LoadAuthorities {

    @Test
    void should_rejectJwt_when_subjectIsMissing() {
      val token = Jwt.withTokenValue(TOKEN).header("alg", "none").claim("other", "value").build();

      Assertions.assertThatExceptionOfType(InvalidBearerTokenException.class)
          .isThrownBy(() -> unitUnderTest.loadAuthorities(token))
          .withMessage("JWT subject must not be null");
      server.verify();
    }

    @Test
    void should_loadAuthorities_when_userInfoContainsACollection() {
      server
          .expect(requestTo(USER_INFO_URI))
          .andExpect(method(HttpMethod.GET))
          .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
          .andRespond(
              withSuccess("{\"authorities\":[\"auth1\",\"auth2\"]}", MediaType.APPLICATION_JSON));

      val result = unitUnderTest.loadAuthorities(jwt("subject"));

      Assertions.assertThat(result)
          .containsExactly(
              new SimpleGrantedAuthority("auth1"), new SimpleGrantedAuthority("auth2"));
      server.verify();
    }

    @Test
    void should_loadAuthorities_when_userInfoContainsAnArray() {
      val client = Mockito.mock(RestClient.class);
      val builder = Mockito.mock(RestClient.Builder.class);
      RestClient.RequestHeadersUriSpec<?> request =
          Mockito.mock(RestClient.RequestHeadersUriSpec.class);
      val response = Mockito.mock(RestClient.ResponseSpec.class);
      Mockito.when(builder.build()).thenReturn(client);
      Mockito.doReturn(request).when(client).get();
      Mockito.doReturn(request).when(request).uri(USER_INFO_URI);
      Mockito.doReturn(request).when(request).headers(Mockito.any());
      Mockito.when(request.retrieve()).thenReturn(response);
      Mockito.when(response.body(Map.class))
          .thenReturn(Map.of("authorities", new String[] {"auth1", "auth2"}));
      val retriever = new UserInfoAuthoritiesRetriever(USER_INFO_URI, builder);

      Assertions.assertThat(retriever.loadAuthorities(jwt("subject")))
          .containsExactly(
              new SimpleGrantedAuthority("auth1"), new SimpleGrantedAuthority("auth2"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"auth1;auth2\"", "true", "42", "{\"role\":\"auth1\"}"})
    void should_returnEmptyList_when_authoritiesHaveUnsupportedType(String authorities) {
      server
          .expect(requestTo(USER_INFO_URI))
          .andRespond(
              withSuccess("{\"authorities\":" + authorities + "}", MediaType.APPLICATION_JSON));

      Assertions.assertThat(unitUnderTest.loadAuthorities(jwt("subject"))).isEmpty();
      server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"authorities\":null}"})
    void should_returnEmptyList_when_authoritiesAreMissingOrNull(String userInfo) {
      server
          .expect(requestTo(USER_INFO_URI))
          .andRespond(withSuccess(userInfo, MediaType.APPLICATION_JSON));

      Assertions.assertThat(unitUnderTest.loadAuthorities(jwt("subject"))).isEmpty();
      server.verify();
    }

    @Test
    void should_sendFreshRequest_when_previousUserInfoRequestFailed() {
      server
          .expect(requestTo(USER_INFO_URI))
          .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
      server
          .expect(requestTo(USER_INFO_URI))
          .andRespond(withSuccess("{\"authorities\":[\"auth1\"]}", MediaType.APPLICATION_JSON));

      Assertions.assertThat(unitUnderTest.loadAuthorities(jwt("subject"))).isEmpty();
      Assertions.assertThat(unitUnderTest.loadAuthorities(jwt("subject")))
          .containsExactly(new SimpleGrantedAuthority("auth1"));
      server.verify();
    }

    @Test
    void should_notCacheResponse_when_userInfoBodyIsEmpty() {
      server.expect(requestTo(USER_INFO_URI)).andRespond(withSuccess());
      server
          .expect(requestTo(USER_INFO_URI))
          .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

      Assertions.assertThat(unitUnderTest.loadAuthorities(jwt("subject"))).isEmpty();
      Assertions.assertThat(unitUnderTest.loadAuthorities(jwt("subject"))).isEmpty();
      server.verify();
    }

    @Test
    void should_loadAuthoritiesFromCache_when_subjectIsAlreadyKnown() {
      server
          .expect(requestTo(USER_INFO_URI))
          .andRespond(withSuccess("{\"authorities\":[\"auth1\"]}", MediaType.APPLICATION_JSON));

      val authorities = unitUnderTest.loadAuthorities(jwt("subject"));
      val cachedAuthorities = unitUnderTest.loadAuthorities(jwt("subject"));

      Assertions.assertThat(authorities).isEqualTo(List.of(new SimpleGrantedAuthority("auth1")));
      Assertions.assertThat(cachedAuthorities).isSameAs(authorities);
      server.verify();
    }

    @Test
    void should_fetchAuthoritiesSeparately_when_subjectsDiffer() {
      server
          .expect(requestTo(USER_INFO_URI))
          .andRespond(withSuccess("{\"authorities\":[\"auth1\"]}", MediaType.APPLICATION_JSON));
      server
          .expect(requestTo(USER_INFO_URI))
          .andRespond(withSuccess("{\"authorities\":[\"auth2\"]}", MediaType.APPLICATION_JSON));

      Assertions.assertThat(unitUnderTest.loadAuthorities(jwt("subject")))
          .containsExactly(new SimpleGrantedAuthority("auth1"));
      Assertions.assertThat(unitUnderTest.loadAuthorities(jwt("other-subject")))
          .containsExactly(new SimpleGrantedAuthority("auth2"));
      server.verify();
    }
  }
}
