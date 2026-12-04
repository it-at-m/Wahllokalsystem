package de.muenchen.oss.wahllokalsystem.authservice.configuration;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import de.muenchen.oss.wahllokalsystem.wls.common.security.configuration.UserInfoAuthoritiesRetriever;
import java.util.List;
import java.util.Map;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class UserInfoAuthoritiesRetrieverTest {
  private static final String USERINFO_URI = "http://localhost:8080/userinfo";
  private MockRestServiceServer server;
  private UserInfoAuthoritiesRetriever unitUnderTest;
  private Jwt jwt;

  @BeforeEach
  void setup() {
    var builder = RestClient.builder();
    server = MockRestServiceServer.bindTo(builder).build();
    unitUnderTest = new UserInfoAuthoritiesRetriever(USERINFO_URI, builder);
    jwt = Mockito.mock(Jwt.class);
    Mockito.when(jwt.getSubject()).thenReturn("subject");
    Mockito.when(jwt.getTokenValue()).thenReturn("token");
  }

  @Test
  void should_loadAuthorities_when_userInfoReturnsCollection() {
    server
        .expect(requestTo(USERINFO_URI))
        .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token"))
        .andRespond(
            withSuccess("{\"authorities\":[\"auth1\",\"auth2\"]}", MediaType.APPLICATION_JSON));

    Assertions.assertThat(unitUnderTest.loadAuthorities(jwt))
        .containsExactlyElementsOf(
            List.of(new SimpleGrantedAuthority("auth1"), new SimpleGrantedAuthority("auth2")));
    server.verify();
  }

  @Test
  void should_loadAuthorities_when_userInfoReturnsArray() {
    var client = Mockito.mock(RestClient.class);
    var request = Mockito.mock(RestClient.RequestHeadersUriSpec.class, Mockito.RETURNS_SELF);
    var response = Mockito.mock(RestClient.ResponseSpec.class);
    Mockito.when(client.get()).thenReturn(request);
    Mockito.when(request.retrieve()).thenReturn(response);
    Mockito.when(response.body(Map.class))
        .thenReturn(Map.of("authorities", new String[] {"auth1"}));
    var builder = Mockito.mock(RestClient.Builder.class);
    Mockito.when(builder.build()).thenReturn(client);
    var retriever = new UserInfoAuthoritiesRetriever(USERINFO_URI, builder);

    Assertions.assertThat(retriever.loadAuthorities(jwt))
        .containsExactly(new SimpleGrantedAuthority("auth1"));
  }

  @Test
  void should_returnEmptyList_when_authoritiesAreNotACollection() {
    server
        .expect(requestTo(USERINFO_URI))
        .andRespond(withSuccess("{\"authorities\":\"auth1\"}", MediaType.APPLICATION_JSON));

    Assertions.assertThat(unitUnderTest.loadAuthorities(jwt)).isEmpty();
    server.verify();
  }

  @Test
  void should_returnEmptyList_when_authoritiesAreMissing() {
    server
        .expect(requestTo(USERINFO_URI))
        .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

    Assertions.assertThat(unitUnderTest.loadAuthorities(jwt)).isEmpty();
    server.verify();
  }

  @Test
  void should_returnEmptyList_when_userInfoRequestFails() {
    server.expect(requestTo(USERINFO_URI)).andRespond(withServerError());

    Assertions.assertThat(unitUnderTest.loadAuthorities(jwt)).isEmpty();
    server.verify();
  }

  @Test
  void should_useCachedAuthorities_when_subjectIsUnchanged() {
    server
        .expect(requestTo(USERINFO_URI))
        .andRespond(withSuccess("{\"authorities\":[\"auth1\"]}", MediaType.APPLICATION_JSON));

    var authorities = unitUnderTest.loadAuthorities(jwt);
    var otherJwt = Mockito.mock(Jwt.class);
    Mockito.when(otherJwt.getSubject()).thenReturn("subject");
    Assertions.assertThat(unitUnderTest.loadAuthorities(otherJwt)).isSameAs(authorities);
    server.verify();
  }
}
