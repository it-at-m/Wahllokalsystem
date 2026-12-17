package de.muenchen.oss.wahllokalsystem.basisdatenservice.configuration;

import static de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants.SPRING_TEST_PROFILE;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import lombok.Data;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
@ActiveProfiles(profiles = {SPRING_TEST_PROFILE})
class SwaggerConfigurationTest {

  @Autowired MockMvc mockMvc;

  @Autowired ObjectMapper objectMapper;

  @Value("${info.application.version}")
  String version;

  @Test
  void should_setVersionInDoc_when_callingApi() throws Exception {
    val request =
        MockMvcRequestBuilders.get("/v3/api-docs/public-apis")
            .contentType(MediaType.APPLICATION_JSON);

    val response = mockMvc.perform(request).andExpect(status().isOk()).andReturn();

    val openApiDoc =
        objectMapper.readValue(response.getResponse().getContentAsString(), OpenApiDoc.class);

    Assertions.assertThat(openApiDoc.getInfo().getVersion()).isNotNull();
    Assertions.assertThat(openApiDoc.getInfo().getVersion()).isEqualTo(version);
    Assertions.assertThat(openApiDoc.getInfo().getTitle()).isEqualTo("Basisdatenservice");
    val document = objectMapper.readTree(response.getResponse().getContentAsString());
    Assertions.assertThat(
            document
                .path("components")
                .path("securitySchemes")
                .path("bearerAuth")
                .path("scheme")
                .asString())
        .isEqualTo("bearer");
  }

  @Test
  void should_useForwardedOriginAndPrefix_when_generatingApiDocs() throws Exception {
    val response =
        mockMvc
            .perform(
                MockMvcRequestBuilders.get("/v3/api-docs/public-apis")
                    .header("X-Forwarded-Proto", "https")
                    .header("X-Forwarded-Host", "example.org")
                    .header("X-Forwarded-Prefix", "/prefix"))
            .andExpect(status().isOk())
            .andReturn();

    val document = objectMapper.readTree(response.getResponse().getContentAsString());
    Assertions.assertThat(document.path("servers").get(0).path("url").asString())
        .isEqualTo("https://example.org/prefix");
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
