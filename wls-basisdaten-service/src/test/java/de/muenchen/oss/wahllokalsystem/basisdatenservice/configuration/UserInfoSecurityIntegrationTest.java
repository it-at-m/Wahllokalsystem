package de.muenchen.oss.wahllokalsystem.basisdatenservice.configuration;

import static de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants.SPRING_TEST_PROFILE;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.tomakehurst.wiremock.client.WireMock;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.service.wahltag.WahltageClient;
import de.muenchen.oss.wahllokalsystem.basisdatenservice.utils.Authorities;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(
    classes = MicroServiceApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    properties = "security.oauth2.resource.user-info-uri=${wiremock.server.baseUrl}/user")
@AutoConfigureMockMvc
@EnableWireMock
@ActiveProfiles(profiles = {SPRING_TEST_PROFILE})
class UserInfoSecurityIntegrationTest {

  @Autowired MockMvc api;

  @MockitoBean JwtDecoder jwtDecoder;

  @MockitoBean WahltageClient wahltageClient;

  @AfterEach
  void teardown() {
    WireMock.reset();
  }

  @Test
  void should_allowAccess_when_userInfoContainsRequiredAuthority() throws Exception {
    configureUserInfo(Authorities.ALL_AUTHORITIES_GET_WAHLTAGE);
    Mockito.when(wahltageClient.getWahltage(Mockito.any())).thenReturn(List.of());

    api.perform(get("/businessActions/wahltage").header(HttpHeaders.AUTHORIZATION, "Bearer token"))
        .andExpect(status().isOk());

    WireMock.verify(
        WireMock.getRequestedFor(WireMock.urlEqualTo("/user"))
            .withHeader(HttpHeaders.AUTHORIZATION, WireMock.equalTo("Bearer token")));
    Mockito.verify(wahltageClient).getWahltage(Mockito.any());
  }

  @Test
  void should_denyAccess_when_userInfoLacksRequiredAuthority() throws Exception {
    configureUserInfo("other-authority");

    api.perform(get("/businessActions/wahltage").header(HttpHeaders.AUTHORIZATION, "Bearer token"))
        .andExpect(status().isForbidden());

    Mockito.verifyNoInteractions(wahltageClient);
  }

  @Test
  void should_denyAccess_when_userInfoEndpointIsUnavailable() throws Exception {
    Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("unavailable").build();
    Mockito.when(jwtDecoder.decode("token")).thenReturn(jwt);
    WireMock.stubFor(WireMock.get("/user").willReturn(WireMock.aResponse().withStatus(503)));

    api.perform(get("/businessActions/wahltage").header(HttpHeaders.AUTHORIZATION, "Bearer token"))
        .andExpect(status().isForbidden());

    WireMock.verify(
        WireMock.getRequestedFor(WireMock.urlEqualTo("/user"))
            .withHeader(HttpHeaders.AUTHORIZATION, WireMock.equalTo("Bearer token")));
    Mockito.verifyNoInteractions(wahltageClient);
  }

  private void configureUserInfo(String... authorities) {
    Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject(authorities[0]).build();
    Mockito.when(jwtDecoder.decode("token")).thenReturn(jwt);
    WireMock.stubFor(
        WireMock.get("/user")
            .willReturn(
                WireMock.okJson(
                    "{\"authorities\":[\"" + String.join("\",\"", authorities) + "\"]}")));
  }
}
