package de.muenchen.oss.wahllokalsystem.basisdatenservice.configuration;

import static de.muenchen.oss.wahllokalsystem.basisdatenservice.TestConstants.SPRING_TEST_PROFILE;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.MicroServiceApplication;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    classes = MicroServiceApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    properties = "service.config.forwarded.use-standard-header=true")
@AutoConfigureMockMvc
@ActiveProfiles(profiles = {SPRING_TEST_PROFILE})
class StandardForwardedHeaderIntegrationTest {

  @Autowired MockMvc api;

  @Autowired ObjectMapper objectMapper;

  @Test
  void should_useForwardedOrigin_when_standardHeaderIsConfigured() throws Exception {
    var response =
        api.perform(
                get("/v3/api-docs/public-apis").header("Forwarded", "proto=https;host=example.org"))
            .andExpect(status().isOk())
            .andReturn();

    var document = objectMapper.readTree(response.getResponse().getContentAsString());
    Assertions.assertThat(document.path("servers").get(0).path("url").asString())
        .isEqualTo("https://example.org");
  }
}
