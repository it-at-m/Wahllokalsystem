package de.muenchen.oss.wahllokalsystem.authservice.client;

import de.muenchen.oss.wahllokalsystem.authservice.eai.infomanagement.client.KonfigurationControllerApi;
import de.muenchen.oss.wahllokalsystem.authservice.eai.infomanagement.client.KonfigurierterWahltagControllerApi;
import de.muenchen.oss.wahllokalsystem.authservice.eai.infomanagement.model.KonfigurationDTO;
import de.muenchen.oss.wahllokalsystem.authservice.rest.exception.ExceptionConstants;
import de.muenchen.oss.wahllokalsystem.authservice.service.LegalLoginIntervalModel;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.TechnischeWlsException;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InfomanagementServiceClientTest {

  private static final String konfigKeyWelcomeMessage = "konfigKeyWelcomeMessage";
  private static final String KONFIG_KEY_EARLIEST_LOGIN = "KONFIG_KEY_EARLIEST_LOGIN";
  private static final String KONFIG_KEY_LATEST_LOGIN = "KONFIG_KEY_LATEST_LOGIN";
  private static final String KONFIG_DATETIME_FORMAT = "dd.MM.yyyy HH:mm";

  private static final String defaultWelcomeMessage = "default welcome message";

  @Mock ExceptionFactory exceptionFactory;

  @Mock KonfigurationControllerApi konfigurationControllerApi;

  @Mock KonfigurierterWahltagControllerApi konfigurierterWahltagControllerApi;

  @InjectMocks InfomanagementServiceClient unitUnderTest;

  @BeforeEach
  void setup() {
    unitUnderTest.konfigDateFormat = KONFIG_DATETIME_FORMAT;
    unitUnderTest.konfigKeyWelcomeMessage = konfigKeyWelcomeMessage;
    unitUnderTest.konfigKeyFruehesterLogin = KONFIG_KEY_EARLIEST_LOGIN;
    unitUnderTest.konfigKeySpaetesterLogin = KONFIG_KEY_LATEST_LOGIN;
    unitUnderTest.defaultWelcomeMessage = defaultWelcomeMessage;
  }

  @Nested
  class GetWelcomeMessage {

    private static final String STANDARDWERT = "standardwert";

    private static Stream<Arguments> welcomeMessageValues() {
      return Stream.of(
          Arguments.of(null, STANDARDWERT),
          Arguments.of("", STANDARDWERT),
          Arguments.of("   ", STANDARDWERT),
          Arguments.of("\t\n", STANDARDWERT),
          Arguments.of("konfiguration wert", "konfiguration wert"),
          Arguments.of("  konfiguration wert  ", "  konfiguration wert  "));
    }

    @ParameterizedTest
    @MethodSource("welcomeMessageValues")
    void should_returnValueOrDefault_when_receivingConfig(
        final String wert, final String expectedMessage) {
      val mockedKonfigurationDTO = new KonfigurationDTO().wert(wert).standardwert(STANDARDWERT);
      Mockito.when(konfigurationControllerApi.getKonfigurationUnauthorized(konfigKeyWelcomeMessage))
          .thenReturn(mockedKonfigurationDTO);

      val result = unitUnderTest.getWelcomeMessage();

      Assertions.assertThat(result).isEqualTo(expectedMessage);
    }

    @Test
    void should_returnDefaultMessage_when_receivingNullFromApi() {
      Mockito.when(konfigurationControllerApi.getKonfigurationUnauthorized(konfigKeyWelcomeMessage))
          .thenReturn(null);

      val result = unitUnderTest.getWelcomeMessage();

      Assertions.assertThat(result).isEqualTo(defaultWelcomeMessage);
    }

    @Test
    void should_returnDefaultMessage_when_theApiThrowsAnException() {
      Mockito.doThrow(new RuntimeException("sth failed"))
          .when(konfigurationControllerApi)
          .getKonfigurationUnauthorized(konfigKeyWelcomeMessage);

      val result = unitUnderTest.getWelcomeMessage();

      Assertions.assertThat(result).isEqualTo(defaultWelcomeMessage);

      Mockito.verify(exceptionFactory)
          .createTechnischeWlsException(ExceptionConstants.KOMMUNIKATIONSFEHLER_MIT_KONFIGSERVICE);
    }
  }

  @Nested
  class GetLegalLoginInterval {

    @Test
    void should_returnInterval_when_apiReturnValues() {
      val earliestLoginDatetime = "22.11.2024 10:23";
      val latestLoginDatetime = "22.11.2024 13:42";

      Mockito.when(
              konfigurationControllerApi.getKonfigurationUnauthorized(KONFIG_KEY_EARLIEST_LOGIN))
          .thenReturn(new KonfigurationDTO().wert(earliestLoginDatetime));
      Mockito.when(konfigurationControllerApi.getKonfigurationUnauthorized(KONFIG_KEY_LATEST_LOGIN))
          .thenReturn(new KonfigurationDTO().wert(latestLoginDatetime));

      val result = unitUnderTest.getLegalLoginInterval();

      val expectedResult =
          new LegalLoginIntervalModel(
              LocalDateTime.parse(
                  earliestLoginDatetime, DateTimeFormatter.ofPattern(KONFIG_DATETIME_FORMAT)),
              LocalDateTime.parse(
                  latestLoginDatetime, DateTimeFormatter.ofPattern(KONFIG_DATETIME_FORMAT)));
      Assertions.assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void should_throwDateTimeException_when_dateTimeStringIsInWrongFormat() {
      val earliestLoginDatetimeInWrongFormat = "2024-11-22T10:23:00.000";
      val latestLoginDatetime = "22.11.2024 13:42";

      Mockito.when(
              konfigurationControllerApi.getKonfigurationUnauthorized(KONFIG_KEY_EARLIEST_LOGIN))
          .thenReturn(new KonfigurationDTO().wert(earliestLoginDatetimeInWrongFormat));
      Mockito.when(konfigurationControllerApi.getKonfigurationUnauthorized(KONFIG_KEY_LATEST_LOGIN))
          .thenReturn(new KonfigurationDTO().wert(latestLoginDatetime));

      Assertions.assertThatThrownBy(() -> unitUnderTest.getLegalLoginInterval())
          .isInstanceOf(DateTimeException.class)
          .hasMessageContaining(earliestLoginDatetimeInWrongFormat);
    }

    @Test
    void should_mapToTechnischeWlsException_when_nonWlsExceptionIsThrownFromAPI() {
      val mockedTechnischeWlsException =
          TechnischeWlsException.withCode("")
              .buildWithMessage("konfiguration controller api call failed");

      Mockito.doThrow(new RuntimeException("konfiguration controller api call failed"))
          .when(konfigurationControllerApi)
          .getKonfigurationUnauthorized(KONFIG_KEY_EARLIEST_LOGIN);
      Mockito.when(
              exceptionFactory.createTechnischeWlsException(
                  ExceptionConstants.KOMMUNIKATIONSFEHLER_MIT_KONFIGSERVICE))
          .thenReturn(mockedTechnischeWlsException);

      Assertions.assertThatThrownBy(() -> unitUnderTest.getLegalLoginInterval())
          .isSameAs(mockedTechnischeWlsException);
    }

    @Test
    void should_reThrowWlsException_when_wlsExceptionisThrownFromAPI() {
      val wlsException =
          TechnischeWlsException.withCode("")
              .buildWithMessage("konfiguration controller api call failed");

      Mockito.doThrow(wlsException)
          .when(konfigurationControllerApi)
          .getKonfigurationUnauthorized(KONFIG_KEY_EARLIEST_LOGIN);

      Assertions.assertThatThrownBy(() -> unitUnderTest.getLegalLoginInterval())
          .isSameAs(wlsException);
    }
  }

  @Nested
  class IsWahltagActive {

    @Test
    void should_returnTrue_when_apiReturnsTrue() {
      val wahltagID = "wahltagID";

      Mockito.when(konfigurierterWahltagControllerApi.isWahltagActive(wahltagID))
          .thenReturn(Boolean.TRUE);

      Assertions.assertThat(unitUnderTest.isWahltagActive(wahltagID)).isTrue();
    }

    @Test
    void should_returnFalse_when_apiReturnsFalse() {
      val wahltagID = "wahltagID";

      Mockito.when(konfigurierterWahltagControllerApi.isWahltagActive(wahltagID))
          .thenReturn(Boolean.FALSE);

      Assertions.assertThat(unitUnderTest.isWahltagActive(wahltagID)).isFalse();
    }

    @Test
    void should_returnFalse_when_apiReturnsNull() {
      val wahltagID = "wahltagID";

      Mockito.when(konfigurierterWahltagControllerApi.isWahltagActive(wahltagID)).thenReturn(null);

      Assertions.assertThat(unitUnderTest.isWahltagActive(wahltagID)).isFalse();
    }

    @Test
    void should_rethrowException_when_apiThrowsWlsException() {
      val wahltagID = "wahltagID";

      val mockedApiWlsException =
          TechnischeWlsException.withCode("").buildWithMessage("is wahltagActive call failed");
      Mockito.doThrow(mockedApiWlsException)
          .when(konfigurierterWahltagControllerApi)
          .isWahltagActive(wahltagID);

      Assertions.assertThatThrownBy(() -> unitUnderTest.isWahltagActive(wahltagID))
          .isSameAs(mockedApiWlsException);
    }

    @Test
    void should_throwWlsException_when_apiThrowsNonWlsException() {
      val wahltagID = "wahltagID";

      val mockedApiNonWlsException = new RuntimeException("is wahltagActive call failed");
      val mockedWrappedWlsException =
          TechnischeWlsException.withCode("").buildWithMessage("is wahltagActive call failed");
      Mockito.doThrow(mockedApiNonWlsException)
          .when(konfigurierterWahltagControllerApi)
          .isWahltagActive(wahltagID);
      Mockito.when(
              exceptionFactory.createTechnischeWlsException(
                  ExceptionConstants.KOMMUNIKATIONSFEHLER_MIT_KONFIGSERVICE))
          .thenReturn(mockedWrappedWlsException);

      Assertions.assertThatThrownBy(() -> unitUnderTest.isWahltagActive(wahltagID))
          .isSameAs(mockedWrappedWlsException);
    }
  }
}
