package de.muenchen.oss.wahllokalsystem.wls.common.exception.errorhandler;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.FachlicheWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.InfrastrukturelleWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.SicherheitsWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.TechnischeWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.WlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.rest.model.WlsExceptionCategory;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.rest.model.WlsExceptionDTO;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionKonstanten;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class WlsResponseErrorHandlerTest {

  @Mock private ObjectMapper objectMapper;

  @Mock private ClientHttpResponse response;

  @Mock private HttpRequest request;

  @InjectMocks private WlsResponseErrorHandler unitUnderTest;

  @Nested
  class Handle {

    @RegisterExtension
    static WireMockExtension server =
        WireMockExtension.newInstance().options(wireMockConfig().dynamicPort()).build();

    @Test
    void should_returnBody_when_restClientReceivesSuccessfulResponse() {
      val builder = RestClient.builder();
      builder.defaultStatusHandler(
          HttpStatusCode::isError, new WlsResponseErrorHandler(JsonMapper.builder().build()));
      val client = builder.build();
      val url = server.baseUrl() + "/resource";
      server.stubFor(
          get(urlEqualTo("/resource"))
              .willReturn(
                  aResponse()
                      .withStatus(HttpStatus.OK.value())
                      .withHeader("Content-Type", MediaType.TEXT_PLAIN_VALUE)
                      .withBody("ok")));

      Assertions.assertThat(client.get().uri(url).retrieve().body(String.class)).isEqualTo("ok");
      server.verify(1, getRequestedFor(urlEqualTo("/resource")));
    }

    @Test
    void should_createTechnischeWlsException_when_restClientReceivesInvalidErrorBody() {
      val builder = RestClient.builder();
      builder.defaultStatusHandler(
          HttpStatusCode::isError, new WlsResponseErrorHandler(JsonMapper.builder().build()));
      val client = builder.build();
      val url = server.baseUrl() + "/resource";
      server.stubFor(
          get(urlEqualTo("/resource"))
              .willReturn(
                  aResponse()
                      .withStatus(HttpStatus.INTERNAL_SERVER_ERROR.value())
                      .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                      .withBody("not json")));

      Assertions.assertThatThrownBy(() -> client.get().uri(url).retrieve().body(String.class))
          .isInstanceOf(TechnischeWlsException.class)
          .satisfies(
              exception -> {
                val wlsException = (TechnischeWlsException) exception;
                Assertions.assertThat(wlsException.getCode())
                    .isEqualTo(ExceptionKonstanten.CODE_ALLGEMEIN_UNBEKANNT);
                Assertions.assertThat(wlsException.getCause()).isNotNull();
              });
      server.verify(1, getRequestedFor(urlEqualTo("/resource")));
    }

    @Test
    void should_createFachlicheWlsException_when_restClientReceivesErrorResponse() {
      val builder = RestClient.builder();
      builder.defaultStatusHandler(
          HttpStatusCode::isError, new WlsResponseErrorHandler(JsonMapper.builder().build()));
      val client = builder.build();
      val url = server.baseUrl() + "/resource";
      server.stubFor(
          get(urlEqualTo("/resource"))
              .willReturn(
                  aResponse()
                      .withStatus(HttpStatus.BAD_REQUEST.value())
                      .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                      .withBody(
                          """
                                                            {"category":"F","code":"code","service":"serviceName","message":"message"}
                                                            """)));

      val exceptionThrown =
          Assertions.catchThrowableOfType(
              FachlicheWlsException.class,
              () -> client.get().uri(url).retrieve().body(String.class));

      assertAllWlsExceptionsAreSetExceptCategory(
          exceptionThrown,
          new WlsExceptionDTO(WlsExceptionCategory.F, "code", "serviceName", "message"));
      server.verify(1, getRequestedFor(urlEqualTo("/resource")));
    }

    @Test
    void should_createWlsException_when_responseContainsWlsExceptionDTOJson() throws Exception {
      val body =
          """
                    {"category":"F","code":"code","service":"serviceName","message":"message"}
                    """;
      Mockito.when(response.getBody())
          .thenReturn(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
      val handler = new WlsResponseErrorHandler(JsonMapper.builder().build());

      val exceptionThrown =
          Assertions.catchThrowableOfType(
              FachlicheWlsException.class, () -> handler.handle(request, response));

      assertAllWlsExceptionsAreSetExceptCategory(
          exceptionThrown,
          new WlsExceptionDTO(WlsExceptionCategory.F, "code", "serviceName", "message"));
    }

    @Test
    void
        should_createFachlicheWlsException_when_responseWlsExceptionDTOWithCategoryFachlichIsGiven()
            throws Exception {
      val mockedResponseBody =
          new ByteArrayInputStream("mocked response body as stream".getBytes());
      Mockito.when(response.getBody()).thenReturn(mockedResponseBody);

      val fachlicheWlsExceptionDTO =
          new WlsExceptionDTO(WlsExceptionCategory.F, "code", "serviceName", "message");
      Mockito.when(objectMapper.readValue(mockedResponseBody, WlsExceptionDTO.class))
          .thenReturn(fachlicheWlsExceptionDTO);

      val exceptionThrown =
          Assertions.catchThrowableOfType(
              FachlicheWlsException.class, () -> unitUnderTest.handle(request, response));

      assertAllWlsExceptionsAreSetExceptCategory(exceptionThrown, fachlicheWlsExceptionDTO);
    }

    @Test
    void
        should_createTechnischeWlsException_when_responseWlsExceptionDTOWithCategoryTechnischIsGiven()
            throws Exception {
      val mockedResponseBody =
          new ByteArrayInputStream("mocked response body as stream".getBytes());
      Mockito.when(response.getBody()).thenReturn(mockedResponseBody);

      val technischeWlsExceptionDTO =
          new WlsExceptionDTO(WlsExceptionCategory.T, "code", "serviceName", "message");
      Mockito.when(objectMapper.readValue(mockedResponseBody, WlsExceptionDTO.class))
          .thenReturn(technischeWlsExceptionDTO);

      val exceptionThrown =
          Assertions.catchThrowableOfType(
              TechnischeWlsException.class, () -> unitUnderTest.handle(request, response));

      assertAllWlsExceptionsAreSetExceptCategory(exceptionThrown, technischeWlsExceptionDTO);
    }

    @Test
    void
        should_createSicherheitsWlsException_when_responseWlsExceptionDTOWithCategorySecurityIsGiven()
            throws Exception {
      val mockedResponseBody =
          new ByteArrayInputStream("mocked response body as stream".getBytes());
      Mockito.when(response.getBody()).thenReturn(mockedResponseBody);

      val sicherheitsWlsExceptionDTO =
          new WlsExceptionDTO(WlsExceptionCategory.S, "code", "serviceName", "message");
      Mockito.when(objectMapper.readValue(mockedResponseBody, WlsExceptionDTO.class))
          .thenReturn(sicherheitsWlsExceptionDTO);

      val exceptionThrown =
          Assertions.catchThrowableOfType(
              SicherheitsWlsException.class, () -> unitUnderTest.handle(request, response));

      assertAllWlsExceptionsAreSetExceptCategory(exceptionThrown, sicherheitsWlsExceptionDTO);
    }

    @Test
    void
        should_createInfrastrukturelleWlsException_when_responseWlsExceptionDTOWithCategoryInfrastructureIsGiven()
            throws Exception {
      val mockedResponseBody =
          new ByteArrayInputStream("mocked response body as stream".getBytes());
      Mockito.when(response.getBody()).thenReturn(mockedResponseBody);

      val infrastrukturelleWlsExceptionDTO =
          new WlsExceptionDTO(WlsExceptionCategory.I, "code", "serviceName", "message");
      Mockito.when(objectMapper.readValue(mockedResponseBody, WlsExceptionDTO.class))
          .thenReturn(infrastrukturelleWlsExceptionDTO);

      val exceptionThrown =
          Assertions.catchThrowableOfType(
              InfrastrukturelleWlsException.class, () -> unitUnderTest.handle(request, response));

      assertAllWlsExceptionsAreSetExceptCategory(exceptionThrown, infrastrukturelleWlsExceptionDTO);
    }

    @Test
    void
        should_unknownTechnischeWlsException_when_exceptionDuringCreationOfExceptionFromResponseOccurred()
            throws Exception {
      val exceptionThrownByMappingResponse = new IOException("something strange happened");
      Mockito.when(response.getBody()).thenThrow(exceptionThrownByMappingResponse);

      val exceptionThrown =
          Assertions.catchThrowableOfType(
              TechnischeWlsException.class, () -> unitUnderTest.handle(request, response));

      val expectedExceptionMessage =
          ExceptionKonstanten.MESSAGE_UNBEKANNTER_FEHLER
              + "\nWegen: "
              + exceptionThrownByMappingResponse.getClass()
              + " mit:\n"
              + exceptionThrownByMappingResponse.getMessage();
      val expectedException =
          TechnischeWlsException.withCode(ExceptionKonstanten.CODE_ALLGEMEIN_UNBEKANNT)
              .inService(ExceptionKonstanten.SERVICE_UNBEKANNT)
              .withCause(exceptionThrownByMappingResponse)
              .buildWithMessage(expectedExceptionMessage);

      assertWlsExceptionPropertiesAreEqual(exceptionThrown, expectedException);
    }

    @Test
    void should_createUnknownTechnischeWlsException_when_causeHasNoMessage() throws Exception {
      val cause = new IOException();
      Mockito.when(response.getBody()).thenThrow(cause);

      val exceptionThrown =
          Assertions.catchThrowableOfType(
              TechnischeWlsException.class, () -> unitUnderTest.handle(request, response));

      Assertions.assertThat(exceptionThrown.getCause()).isSameAs(cause);
      Assertions.assertThat(exceptionThrown.getMessage())
          .isEqualTo(
              ExceptionKonstanten.MESSAGE_UNBEKANNTER_FEHLER + "\nWegen: " + cause.getClass());
    }

    private void assertAllWlsExceptionsAreSetExceptCategory(
        final WlsException exceptionToCheck, final WlsExceptionDTO dataToBeSet) {
      // category muss nicht geprüft werden da diese durch die Exception-Klasse gesetzt wird (siehe
      // deren Konstruktor)
      Assertions.assertThat(exceptionToCheck.getCode()).isEqualTo(dataToBeSet.code());
      Assertions.assertThat(exceptionToCheck.getMessage()).isEqualTo(dataToBeSet.message());
      Assertions.assertThat(exceptionToCheck.getServiceName()).isEqualTo(dataToBeSet.service());
      Assertions.assertThat(exceptionToCheck.getCause()).isNull();
    }

    private void assertWlsExceptionPropertiesAreEqual(
        final WlsException actual, final WlsException expected) {
      Assertions.assertThat(actual.getCause()).isEqualTo(expected.getCause());
      Assertions.assertThat(actual.getCode()).isEqualTo(expected.getCode());
      Assertions.assertThat(actual.getCategory()).isEqualTo(expected.getCategory());
      Assertions.assertThat(actual.getServiceName()).isEqualTo(expected.getServiceName());
      Assertions.assertThat(actual.getMessage()).isEqualTo(expected.getMessage());
    }
  }
}
