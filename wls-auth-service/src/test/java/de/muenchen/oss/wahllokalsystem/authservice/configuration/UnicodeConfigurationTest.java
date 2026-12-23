/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.authservice.configuration;

import static de.muenchen.oss.wahllokalsystem.authservice.TestConstants.SPRING_NO_SECURITY_PROFILE;
import static de.muenchen.oss.wahllokalsystem.authservice.TestConstants.SPRING_TEST_PROFILE;

import de.muenchen.oss.wahllokalsystem.authservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.authservice.domain.UserRepository;
import de.muenchen.oss.wahllokalsystem.authservice.rest.WahlbezirksartDTO;
import de.muenchen.oss.wahllokalsystem.authservice.rest.WahllokalUserInfoDTO;
import de.muenchen.oss.wahllokalsystem.authservice.rest.WbidWahlnummerDTO;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.filter.ForwardedHeaderFilter;
import tools.jackson.databind.ObjectMapper;

@AutoConfigureRestTestClient
@SpringBootTest(
    classes = {MicroServiceApplication.class},
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
      "spring.datasource.url=jdbc:h2:mem:testexample;DB_CLOSE_ON_EXIT=FALSE",
      "refarch.gracefulshutdown.pre-wait-seconds=0"
    })
@ActiveProfiles(
    profiles = {SPRING_TEST_PROFILE, SPRING_NO_SECURITY_PROFILE, Profiles.DUMMY_CLIENTS})
class UnicodeConfigurationTest {

  private static final String AUTH_ENDPOINT_URL = "/generateAndExportWahllokalbenutzer/";

  /** Decomposed string: String "Ä-é" represented with unicode letters "A◌̈-e◌́" */
  private static final String TEXT_ATTRIBUTE_DECOMPOSED = "\u0041\u0308-\u0065\u0301";

  /** Composed string: String "Ä-é" represented with unicode letters "Ä-é". */
  private static final String TEXT_ATTRIBUTE_COMPOSED = "\u00c4-\u00e9";

  @Autowired private RestTestClient restTestClient;

  @Autowired private UserRepository userRepository;

  @Autowired private ServletContext servletContext;

  @Autowired private FilterRegistrationBean<ForwardedHeaderFilter> forwardedHeaderFilter;

  @Value("${service.config.user.sizeOfTeam:5}")
  int sizeOfTeam;

  @ParameterizedTest
  @ValueSource(strings = {"application/json", "application/json;charset=UTF-8"})
  void should_normalizeRequest_when_givenDecomposedString(String contentType) {
    val wahltagID = "wahltag" + contentType.hashCode();
    val wahllokalUser =
        new WahllokalUserInfoDTO(
            "wahlbezirknummer",
            LocalDate.now(),
            "wbzID",
            WahlbezirksartDTO.UWB,
            List.of(
                new WbidWahlnummerDTO(
                    TEXT_ATTRIBUTE_DECOMPOSED,
                    TEXT_ATTRIBUTE_DECOMPOSED,
                    TEXT_ATTRIBUTE_DECOMPOSED)));

    val response =
        restTestClient
            .post()
            .uri(AUTH_ENDPOINT_URL + wahltagID)
            .contentType(MediaType.parseMediaType(contentType))
            .body(List.of(wahllokalUser))
            .exchange()
            .returnResult();
    Assertions.assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED);

    val users = userRepository.findByWahltagID(wahltagID);
    Assertions.assertThat(users).hasSize(sizeOfTeam);
    val expectedJson =
        new ObjectMapper()
            .readTree(
                """
                {"wbid_wahlnummer":[{"wahlbezirkID":"%s","wahlnummer":"%s","wahlID":"%s"}]}
                """
                    .formatted(
                        TEXT_ATTRIBUTE_COMPOSED, TEXT_ATTRIBUTE_COMPOSED, TEXT_ATTRIBUTE_COMPOSED));
    Assertions.assertThat(users)
        .allSatisfy(user ->
            Assertions.assertThat(new ObjectMapper().readTree(user.getWbid_wahlnummer()))
                .isEqualTo(expectedJson));
  }

  @Test
  void should_registerCommonFiltersOnce_when_applicationStarts() {
    val classNames =
        servletContext.getFilterRegistrations().values().stream()
            .map(registration -> registration.getClassName())
            .toList();
    Assertions.assertThat(classNames)
        .containsOnlyOnce("de.muenchen.oss.wahllokalsystem.wls.common.web.CacheControlFilter")
        .containsOnlyOnce(
            "de.muenchen.oss.wahllokalsystem.wls.common.web.nfcconverter.NfcRequestFilter")
        .containsOnlyOnce("org.springframework.web.filter.ForwardedHeaderFilter");
  }

  @Test
  void should_useProxyHeaders_when_requestIsForwarded() throws Exception {
    val request = new MockHttpServletRequest("GET", "/login");
    request.setServerName("internal");
    request.addHeader("X-Forwarded-Proto", "https");
    request.addHeader("X-Forwarded-Host", "auth.example.test");
    request.addHeader("X-Forwarded-Prefix", "/auth");
    val chain = new MockFilterChain();

    forwardedHeaderFilter.getFilter().doFilter(request, new MockHttpServletResponse(), chain);

    val forwardedRequest = (HttpServletRequest) chain.getRequest();
    Assertions.assertThat(forwardedRequest.getScheme()).isEqualTo("https");
    Assertions.assertThat(forwardedRequest.getServerName()).isEqualTo("auth.example.test");
    Assertions.assertThat(forwardedRequest.getContextPath()).isEqualTo("/auth");
  }

  @Test
  void should_returnCacheControlHeader_when_accessingEndpoint() {
    val response =
        restTestClient.get().uri("/authserver/logouturl").exchange().returnResult(String.class);

    Assertions.assertThat(response.getResponseHeaders().getCacheControl())
        .isEqualTo("no-cache, no-store, must-revalidate");
  }
}
