package de.muenchen.oss.wahllokalsystem.basisdatenservice.configuration;

import jakarta.servlet.http.HttpServletRequest;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class ForwardedHeaderConfigurationTest {

  @Nested
  class ForwardedHeaderFilter {

    @Test
    void should_applyForwardedHeaders_when_standardHeaderIsConfigured() throws Exception {
      var request = new MockHttpServletRequest("GET", "/test");
      request.addHeader("Forwarded", "proto=https;host=example.org");
      var filter = new ForwardedHeaderConfiguration().forwardedHeaderFilter(true).getFilter();

      filter.doFilter(
          request,
          new MockHttpServletResponse(),
          (filteredRequest, response) -> {
            var httpRequest = (HttpServletRequest) filteredRequest;
            Assertions.assertThat(httpRequest.getScheme()).isEqualTo("https");
            Assertions.assertThat(httpRequest.getServerName()).isEqualTo("example.org");
          });
    }

    @Test
    void should_applyXForwardedHeadersAndPrefix_when_standardHeaderIsDisabled() throws Exception {
      var request = new MockHttpServletRequest("GET", "/test");
      request.addHeader("X-Forwarded-Proto", "https");
      request.addHeader("X-Forwarded-Host", "example.org");
      request.addHeader("X-Forwarded-Prefix", "/prefix");
      var filter = new ForwardedHeaderConfiguration().forwardedHeaderFilter(false).getFilter();

      filter.doFilter(
          request,
          new MockHttpServletResponse(),
          (filteredRequest, response) -> {
            var httpRequest = (HttpServletRequest) filteredRequest;
            Assertions.assertThat(httpRequest.getScheme()).isEqualTo("https");
            Assertions.assertThat(httpRequest.getServerName()).isEqualTo("example.org");
            Assertions.assertThat(httpRequest.getContextPath()).isEqualTo("/prefix");
          });
    }
  }
}
