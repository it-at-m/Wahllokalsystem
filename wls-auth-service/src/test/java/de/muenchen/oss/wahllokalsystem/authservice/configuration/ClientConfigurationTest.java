package de.muenchen.oss.wahllokalsystem.authservice.configuration;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.fasterxml.jackson.annotation.JsonInclude;
import de.muenchen.oss.wahllokalsystem.authservice.eai.infomanagement.ApiClient;
import de.muenchen.oss.wahllokalsystem.authservice.eai.infomanagement.client.KonfigurationControllerApi;
import de.muenchen.oss.wahllokalsystem.authservice.eai.infomanagement.model.KonfigurierterWahltagDTO;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.FachlicheWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.security.OAuth2TokenInterceptor;
import java.time.LocalDate;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

class ClientConfigurationTest {

  private MockRestServiceServer server;
  private KonfigurationControllerApi api;
  private RestClient client;

  @BeforeEach
  void setup() throws Exception {
    var config = new ClientConfiguration();
    var mapper = JsonMapper.builder().build();
    var interceptor = Mockito.mock(OAuth2TokenInterceptor.class);
    Mockito.when(interceptor.intercept(Mockito.any(), Mockito.any(), Mockito.any()))
        .thenAnswer(
            invocation ->
                invocation
                    .<ClientHttpRequestExecution>getArgument(2)
                    .execute(invocation.getArgument(0), invocation.getArgument(1)));
    var builder = RestClient.builder();
    server = MockRestServiceServer.bindTo(builder).build();
    client = config.restClient(builder, config.wlsResponseErrorHandler(mapper), interceptor);
    var apiClient = new ApiClient(client);
    apiClient.setBasePath("http://example.test");
    api = new KonfigurationControllerApi(apiClient);
  }

  @Nested
  class JsonConversion {
    @Test
    void should_serializeAndDeserializeDate_when_exchangingGeneratedModel() {
      var date = LocalDate.of(2026, 3, 8);
      var body = new KonfigurierterWahltagDTO().wahltag(date).wahltagID("id");
      server
          .expect(requestTo("http://example.test/date"))
          .andExpect(content().json("{\"wahltag\":\"2026-03-08\",\"wahltagID\":\"id\"}"))
          .andRespond(
              withSuccess(
                  "{\"wahltag\":\"2026-03-08\",\"wahltagID\":\"id\"}", MediaType.APPLICATION_JSON));

      var result =
          client
              .post()
              .uri("http://example.test/date")
              .contentType(MediaType.APPLICATION_JSON)
              .body(body)
              .retrieve()
              .body(KonfigurierterWahltagDTO.class);

      Assertions.assertThat(result).isNotNull();
      Assertions.assertThat(result.getWahltag()).isEqualTo(date);
      Assertions.assertThat(result.getWahltagID()).isEqualTo("id");
      server.verify();
    }

    @Test
    void should_handleNullableValues_when_usingGeneratedJackson3Mapper() {
      var mapper = ApiClient.createDefaultMapper(null);

      Assertions.assertThat(
              mapper.writeValueAsString(new NullablePayload(JsonNullable.undefined())))
          .isEqualTo("{}");
      Assertions.assertThat(mapper.writeValueAsString(new NullablePayload(JsonNullable.of(null))))
          .isEqualTo("{\"value\":null}");
      Assertions.assertThat(mapper.writeValueAsString(new NullablePayload(JsonNullable.of("test"))))
          .isEqualTo("{\"value\":\"test\"}");
      Assertions.assertThat(mapper.readValue("{\"value\":null}", NullablePayload.class).value())
          .isEqualTo(JsonNullable.of(null));
    }

    @Test
    void should_serializeAndDeserializeDate_when_usingGeneratedRestClient() {
      var builder = ApiClient.buildRestClientBuilder();
      var generatedServer = MockRestServiceServer.bindTo(builder).build();
      var date = LocalDate.of(2026, 3, 8);
      var body = new KonfigurierterWahltagDTO().wahltag(date).wahltagID("id");
      generatedServer
          .expect(requestTo("http://example.test/date"))
          .andExpect(content().json("{\"wahltag\":\"2026-03-08\",\"wahltagID\":\"id\"}"))
          .andRespond(
              withSuccess(
                  "{\"wahltag\":\"2026-03-08\",\"wahltagID\":\"id\",\"unknown\":true}",
                  MediaType.APPLICATION_JSON));

      var result =
          builder
              .build()
              .post()
              .uri("http://example.test/date")
              .contentType(MediaType.APPLICATION_JSON)
              .body(body)
              .retrieve()
              .body(KonfigurierterWahltagDTO.class);

      Assertions.assertThat(result).isNotNull();
      Assertions.assertThat(result.getWahltag()).isEqualTo(date);
      Assertions.assertThat(result.getWahltagID()).isEqualTo("id");
      generatedServer.verify();
    }
  }

  @Nested
  class GetKonfiguration {
    @Test
    void should_deserializeResponse_when_serviceReturnsConfiguration() {
      server
          .expect(requestTo("http://example.test/businessActions/konfigurationUnauthorized/key"))
          .andRespond(
              withSuccess("{\"wert\":\"value\",\"unknown\":true}", MediaType.APPLICATION_JSON));

      Assertions.assertThat(api.getKonfigurationUnauthorized("key").getWert()).isEqualTo("value");
      server.verify();
    }

    @Test
    void should_propagateWlsException_when_serviceReturnsError() {
      server
          .expect(requestTo("http://example.test/businessActions/konfigurationUnauthorized/key"))
          .andRespond(
              withBadRequest()
                  .contentType(MediaType.APPLICATION_JSON)
                  .body(
                      "{\"category\":\"F\",\"code\":\"123\",\"service\":\"test\",\"message\":\"error\"}"));

      Assertions.assertThatThrownBy(() -> api.getKonfigurationUnauthorized("key"))
          .isInstanceOf(FachlicheWlsException.class);
      server.verify();
    }
  }

  @JsonInclude(JsonInclude.Include.NON_ABSENT)
  private record NullablePayload(JsonNullable<String> value) {}
}
