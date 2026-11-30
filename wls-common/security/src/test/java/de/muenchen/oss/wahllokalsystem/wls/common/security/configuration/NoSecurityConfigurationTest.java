package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = SecurityConfigurationTest.TestApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("no-security")
class NoSecurityConfigurationTest {
  @Autowired MockMvc api;

  @Test
  void should_allowAnonymousRequest_when_noSecurityProfileIsActive() throws Exception {
    api.perform(get("/protected")).andExpect(status().isOk());
  }

  @Test
  void should_notRequireCsrf_when_noSecurityProfileIsActive() throws Exception {
    api.perform(post("/protected")).andExpect(status().isMethodNotAllowed());
  }
}
