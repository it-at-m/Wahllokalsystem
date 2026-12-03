package de.muenchen.oss.wahllokalsystem.authservice.configuration;

import static de.muenchen.oss.wahllokalsystem.authservice.TestConstants.SPRING_TEST_PROFILE;

import de.muenchen.oss.wahllokalsystem.authservice.MicroServiceApplication;
import lombok.Data;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    classes = MicroServiceApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@AutoConfigureMetrics
@ActiveProfiles(profiles = {SPRING_TEST_PROFILE, Profiles.DUMMY_CLIENTS})
class SwaggerConfigurationTest {

  @Autowired MockMvc mockMvc;

  @Autowired ObjectMapper objectMapper;

  @Value("${info.application.version}")
  String version;

  @Test
  void should_returnVersion_when_setInApiDoc() throws Exception {
    val request =
        MockMvcRequestBuilders.get("/v3/api-docs/public-apis")
            .contentType(MediaType.APPLICATION_JSON);

    val response = mockMvc.perform(request).andReturn();

    val openApiDoc =
        objectMapper.readValue(response.getResponse().getContentAsString(), OpenApiDoc.class);

    Assertions.assertThat(openApiDoc.getInfo().getVersion()).isNotNull();
    Assertions.assertThat(openApiDoc.getInfo().getVersion()).isEqualTo(version);
    Assertions.assertThat(openApiDoc.getInfo().getTitle()).isEqualTo("Auth Service");
  }

  @Data
  private static class OpenApiDoc {

    private Info info;

    @Data
    private static class Info {
      private String version;
      private String title;
    }
  }
}
