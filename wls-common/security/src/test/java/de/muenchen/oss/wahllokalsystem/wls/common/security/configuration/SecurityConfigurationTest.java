package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.muenchen.oss.wahllokalsystem.wls.common.security.filter.UserMdcFilter;
import de.muenchen.oss.wahllokalsystem.wls.common.security.filter.UsernameResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@SpringBootTest(
    classes = SecurityConfigurationTest.TestApplication.class,
    properties = "security.oauth2.resource.user-info-uri=http://localhost/userinfo")
@AutoConfigureMockMvc
class SecurityConfigurationTest {
  @Autowired MockMvc api;
  @Autowired JwtDecoder mockedJwtDecoder;
  @Autowired UserInfoServer userInfoServer;

  @BeforeEach
  void setup() {
    userInfoServer.server().reset();
  }

  @Test
  void should_returnUnauthorized_when_requestIsAnonymous() throws Exception {
    api.perform(get("/protected")).andExpect(status().isUnauthorized());
  }

  @Test
  void should_returnUnauthorized_when_noAdditionalPublicEndpointsAreConfigured() throws Exception {
    api.perform(get("/businessActions/loginCheck/123")).andExpect(status().isUnauthorized());
    api.perform(get("/businessActions/konfigurationUnauthorized/key"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void should_allowHealthEndpoint_when_requestIsAnonymous() throws Exception {
    api.perform(get("/actuator/health")).andExpect(status().isOk());
  }

  @Test
  void should_returnUnauthorized_when_bearerTokenHasNoSubject() throws Exception {
    var jwt =
        Jwt.withTokenValue("token-without-subject")
            .header("alg", "none")
            .claim("other", "value")
            .build();
    Mockito.when(mockedJwtDecoder.decode("token-without-subject")).thenReturn(jwt);

    api.perform(get("/protected").header(HttpHeaders.AUTHORIZATION, "Bearer token-without-subject"))
        .andExpect(status().isUnauthorized());

    userInfoServer.server().verify();
  }

  @Test
  void should_allowProtectedEndpoint_when_validBearerTokenIsProvided() throws Exception {
    var jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user").build();
    Mockito.when(mockedJwtDecoder.decode("token")).thenReturn(jwt);
    userInfoServer
        .server()
        .expect(requestTo("http://localhost/userinfo"))
        .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token"))
        .andRespond(withSuccess("{\"authorities\":[\"authority\"]}", MediaType.APPLICATION_JSON));

    api.perform(get("/protected").header("Authorization", "Bearer token"))
        .andExpect(status().isOk());

    userInfoServer.server().verify();
  }

  @SpringBootConfiguration
  @EnableAutoConfiguration
  @Import({SecurityConfiguration.class, NoSecurityConfiguration.class, TestController.class})
  static class TestApplication {
    @Bean
    JwtDecoder jwtDecoder() {
      return Mockito.mock(JwtDecoder.class);
    }

    @Bean
    UserInfoServer userInfoServer() {
      var builder = RestClient.builder();
      return new UserInfoServer(builder, MockRestServiceServer.bindTo(builder).build());
    }

    @Bean
    @Primary
    RestClient.Builder testRestClientBuilder(UserInfoServer userInfoServer) {
      return userInfoServer.builder();
    }

    @Bean
    UserMdcFilter userMdcFilter() {
      return new UserMdcFilter(Mockito.mock(UsernameResolver.class));
    }
  }

  record UserInfoServer(RestClient.Builder builder, MockRestServiceServer server) {}

  @RestController
  static class TestController {
    @GetMapping({
      "/protected",
      "/actuator/health",
      "/businessActions/loginCheck/{id}",
      "/businessActions/konfigurationUnauthorized/{key}",
      "/unrelated"
    })
    String endpoint() {
      return "ok";
    }
  }
}
