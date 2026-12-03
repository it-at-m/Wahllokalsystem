package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    classes = {
      SecurityConfigurationTest.TestApplication.class,
      AdditionalPublicEndpointsSecurityTest.PublicEndpointsConfiguration.class
    },
    properties = "security.oauth2.resource.user-info-uri=http://localhost/userinfo")
@AutoConfigureMockMvc
class AdditionalPublicEndpointsSecurityTest {

  @Autowired MockMvc api;

  @Test
  void should_allowAdditionalEndpoints_when_requestIsAnonymous() throws Exception {
    api.perform(get("/businessActions/loginCheck/123")).andExpect(status().isOk());
    api.perform(get("/businessActions/konfigurationUnauthorized/key")).andExpect(status().isOk());
  }

  @Test
  void should_allowDefaultPublicEndpoint_when_additionalEndpointsAreConfigured() throws Exception {
    api.perform(get("/actuator/health")).andExpect(status().isOk());
  }

  @Test
  void should_returnUnauthorized_when_requestIsNotExplicitlyPublic() throws Exception {
    api.perform(get("/protected")).andExpect(status().isUnauthorized());
    api.perform(get("/unrelated")).andExpect(status().isUnauthorized());
    api.perform(get("/businessActions/loginCheckOther/123")).andExpect(status().isUnauthorized());
  }

  @TestConfiguration(proxyBeanMethods = false)
  static class PublicEndpointsConfiguration {

    @Bean
    AdditionalPublicEndpoints loginCheckPublicEndpoints() {
      return new AdditionalPublicEndpoints(
          List.of(
              PathPatternRequestMatcher.withDefaults().matcher("/businessActions/loginCheck/**")));
    }

    @Bean
    AdditionalPublicEndpoints konfigurationPublicEndpoints() {
      return new AdditionalPublicEndpoints(
          List.of(
              PathPatternRequestMatcher.withDefaults()
                  .matcher("/businessActions/konfigurationUnauthorized/**")));
    }

    @Bean
    RequestMatcher unrelatedRequestMatcher() {
      return PathPatternRequestMatcher.withDefaults().matcher("/unrelated");
    }
  }
}
