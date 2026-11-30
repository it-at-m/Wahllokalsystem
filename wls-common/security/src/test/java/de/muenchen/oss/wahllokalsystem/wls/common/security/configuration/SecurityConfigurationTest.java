package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.muenchen.oss.wahllokalsystem.wls.common.security.filter.UserMdcFilter;
import de.muenchen.oss.wahllokalsystem.wls.common.security.filter.UsernameResolver;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@SpringBootTest(
    classes = SecurityConfigurationTest.TestApplication.class,
    properties = "security.oauth2.resource.user-info-uri=http://localhost/userinfo")
@AutoConfigureMockMvc
class SecurityConfigurationTest {
  @Autowired MockMvc api;
  @Autowired JwtDecoder jwtDecoder;
  @Autowired RestTemplate userInfoClient;

  @Test
  void should_returnUnauthorized_when_requestIsAnonymous() throws Exception {
    api.perform(get("/protected")).andExpect(status().isUnauthorized());
  }

  @Test
  void should_allowHealthEndpoint_when_requestIsAnonymous() throws Exception {
    api.perform(get("/actuator/health")).andExpect(status().isOk());
  }

  @Test
  void should_allowProtectedEndpoint_when_validBearerTokenIsProvided() throws Exception {
    var jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user").build();
    Mockito.when(jwtDecoder.decode("token")).thenReturn(jwt);
    Mockito.when(
            userInfoClient.exchange(
                Mockito.eq("http://localhost/userinfo"),
                Mockito.eq(HttpMethod.GET),
                Mockito.<HttpEntity<?>>any(),
                Mockito.eq(Map.class)))
        .thenReturn(ResponseEntity.ok(Map.of("authorities", List.of("authority"))));

    api.perform(get("/protected").header("Authorization", "Bearer token"))
        .andExpect(status().isOk());

    Mockito.verify(userInfoClient)
        .exchange(
            Mockito.eq("http://localhost/userinfo"),
            Mockito.eq(HttpMethod.GET),
            Mockito.<HttpEntity<?>>any(),
            Mockito.eq(Map.class));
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
    RestTemplate userInfoClient() {
      return Mockito.mock(RestTemplate.class);
    }

    @Bean
    @Primary
    RestTemplateBuilder testRestTemplateBuilder(RestTemplate userInfoClient) {
      var builder = Mockito.mock(RestTemplateBuilder.class);
      Mockito.when(builder.build()).thenReturn(userInfoClient);
      return builder;
    }

    @Bean
    UserMdcFilter userMdcFilter() {
      return new UserMdcFilter(Mockito.mock(UsernameResolver.class));
    }
  }

  @RestController
  static class TestController {
    @GetMapping({"/protected", "/actuator/health"})
    String endpoint() {
      return "ok";
    }
  }
}
