package de.muenchen.oss.wahllokalsystem.authservice.client;

import static de.muenchen.oss.wahllokalsystem.authservice.TestConstants.SPRING_TEST_PROFILE;

import com.sun.net.httpserver.HttpServer;
import de.muenchen.oss.wahllokalsystem.authservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.authservice.configuration.Profiles;
import de.muenchen.oss.wahllokalsystem.authservice.eai.infomanagement.model.KonfigurierterWahltagDTO;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.FachlicheWlsException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(classes = MicroServiceApplication.class)
@ActiveProfiles({SPRING_TEST_PROFILE, Profiles.DUMMY_LDAP})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class InfomanagementServiceClientIntegrationTest {

  private static final AtomicReference<StubResponse> RESPONSE = new AtomicReference<>();
  private static final List<RecordedRequest> REQUESTS = new CopyOnWriteArrayList<>();
  private static final HttpServer SERVER = createServer();

  @Autowired InfomanagementServiceClient unitUnderTest;

  @Autowired RestClient restClient;

  @Autowired ObjectMapper objectMapper;

  @DynamicPropertySource
  static void configureBasePath(final DynamicPropertyRegistry registry) {
    registry.add(
        "service.config.clients.infomanagement.basepath",
        InfomanagementServiceClientIntegrationTest::basePath);
  }

  @BeforeEach
  void setup() {
    REQUESTS.clear();
    RESPONSE.set(null);
  }

  @AfterEach
  void teardown() {
    SecurityContextHolder.clearContext();
  }

  @AfterAll
  static void stopServer() {
    SERVER.stop(0);
  }

  @Nested
  class GetWelcomeMessage {

    @Test
    void should_returnConfiguredMessage_when_serviceReturnsJson() {
      RESPONSE.set(new StubResponse(200, "{\"wert\":\"Willkommen\",\"unknown\":true}"));
      var token =
          new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "test-token", null, null);
      SecurityContextHolder.getContext()
          .setAuthentication(
              UsernamePasswordAuthenticationToken.authenticated("user", token, List.of()));

      Assertions.assertThat(unitUnderTest.getWelcomeMessage()).isEqualTo("Willkommen");
      Assertions.assertThat(REQUESTS)
          .containsExactly(
              new RecordedRequest(
                  "GET",
                  "/businessActions/konfigurationUnauthorized/WILLKOMMENSTEXT",
                  "Bearer test-token",
                  null,
                  ""));
    }
  }

  @Nested
  class GetLegalLoginInterval {

    @Test
    void should_propagateWlsException_when_serviceReturnsError() {
      RESPONSE.set(
          new StubResponse(
              400,
              "{\"category\":\"F\",\"code\":\"123\",\"service\":\"test\",\"message\":\"error\"}"));

      Assertions.assertThatThrownBy(() -> unitUnderTest.getLegalLoginInterval())
          .isInstanceOfSatisfying(
              FachlicheWlsException.class,
              exception -> {
                Assertions.assertThat(exception.getCode()).isEqualTo("123");
                Assertions.assertThat(exception.getServiceName()).isEqualTo("test");
                Assertions.assertThat(exception.getMessage()).isEqualTo("error");
              });
      Assertions.assertThat(REQUESTS).hasSize(1);
      Assertions.assertThat(REQUESTS.getFirst().path())
          .isEqualTo("/businessActions/konfigurationUnauthorized/FRUEHESTE_LOGIN_UHRZEIT");
    }
  }

  @Nested
  class JsonConversion {

    @Test
    void should_exchangeGeneratedModel_when_usingApplicationRestClient() {
      var date = LocalDate.of(2026, 3, 8);
      var body = new KonfigurierterWahltagDTO().wahltag(date).wahltagID("id");
      var json = "{\"wahltag\":\"2026-03-08\",\"wahltagID\":\"id\"}";
      RESPONSE.set(new StubResponse(200, json));

      var result =
          restClient
              .post()
              .uri(basePath() + "/date")
              .contentType(MediaType.APPLICATION_JSON)
              .body(body)
              .retrieve()
              .body(KonfigurierterWahltagDTO.class);

      Assertions.assertThat(result).isNotNull();
      Assertions.assertThat(result.getWahltag()).isEqualTo(date);
      Assertions.assertThat(result.getWahltagID()).isEqualTo("id");
      Assertions.assertThat(REQUESTS).hasSize(1);
      var request = REQUESTS.getFirst();
      Assertions.assertThat(request.method()).isEqualTo("POST");
      Assertions.assertThat(request.path()).isEqualTo("/date");
      Assertions.assertThat(request.contentType()).startsWith(MediaType.APPLICATION_JSON_VALUE);
      var requestJson = objectMapper.readTree(request.body());
      Assertions.assertThat(requestJson.get("wahltag").asString()).isEqualTo("2026-03-08");
      Assertions.assertThat(requestJson.get("wahltagID").asString()).isEqualTo("id");
    }
  }

  private static String basePath() {
    return "http://localhost:" + SERVER.getAddress().getPort();
  }

  private static HttpServer createServer() {
    try {
      var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
      server.createContext(
          "/",
          exchange -> {
            try (exchange) {
              REQUESTS.add(
                  new RecordedRequest(
                      exchange.getRequestMethod(),
                      exchange.getRequestURI().getPath(),
                      exchange.getRequestHeaders().getFirst(HttpHeaders.AUTHORIZATION),
                      exchange.getRequestHeaders().getFirst(HttpHeaders.CONTENT_TYPE),
                      new String(
                          exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
              var response = RESPONSE.get();
              var bytes = response.body().getBytes(StandardCharsets.UTF_8);
              exchange
                  .getResponseHeaders()
                  .set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
              exchange.sendResponseHeaders(response.status(), bytes.length);
              exchange.getResponseBody().write(bytes);
            }
          });
      server.start();
      return server;
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to start test server", exception);
    }
  }

  private record StubResponse(int status, String body) {}

  private record RecordedRequest(
      String method, String path, String authorization, String contentType, String body) {}
}
