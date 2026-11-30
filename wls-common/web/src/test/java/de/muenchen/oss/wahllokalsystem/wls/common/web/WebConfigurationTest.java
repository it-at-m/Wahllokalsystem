package de.muenchen.oss.wahllokalsystem.wls.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.wahllokalsystem.wls.common.web.nfcconverter.NfcRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterConfig;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.filter.ForwardedHeaderFilter;

class WebConfigurationTest {

  @Nested
  class CacheControl {
    @Test
    void should_addCacheControlHeader_when_headerIsMissing() throws Exception {
      var registration = new CacheControlConfiguration().cacheControlFilter();
      var request = new MockHttpServletRequest();
      var response = new MockHttpServletResponse();
      var chain = Mockito.mock(FilterChain.class);

      registration.getFilter().doFilter(request, response, chain);

      assertThat(registration.getUrlPatterns()).containsExactly("/*");
      assertThat(response.getHeader(HttpHeaders.CACHE_CONTROL))
          .isEqualTo("no-cache, no-store, must-revalidate");
      Mockito.verify(chain).doFilter(request, response);
    }

    @Test
    void should_preserveCacheControlHeader_when_headerIsPresent() throws Exception {
      var response = new MockHttpServletResponse();
      response.setHeader(HttpHeaders.CACHE_CONTROL, "public");

      new CacheControlConfiguration()
          .cacheControlFilter()
          .getFilter()
          .doFilter(new MockHttpServletRequest(), response, Mockito.mock(FilterChain.class));

      assertThat(response.getHeader(HttpHeaders.CACHE_CONTROL)).isEqualTo("public");
    }
  }

  @Nested
  class ForwardedHeaders {
    @Test
    void should_registerFilter_when_configurationIsCreated() {
      var registration = new ForwardedHeaderConfiguration().forwardedHeaderFilter();
      assertThat(registration.getFilter()).isInstanceOf(ForwardedHeaderFilter.class);
      assertThat(registration.getUrlPatterns()).containsExactly("/*");
    }
  }

  @Nested
  class Unicode {
    @Test
    void should_registerNfcFilter_when_configurationIsImported() {
      new WebApplicationContextRunner()
          .withUserConfiguration(UnicodeConfiguration.class)
          .run(
              context -> {
                assertThat(context).hasSingleBean(NfcRequestFilter.class);
                var registration =
                    context
                        .getBean(UnicodeConfiguration.class)
                        .nfcRequestFilterRegistration(context.getBean(NfcRequestFilter.class));
                assertThat(registration.getUrlPatterns()).containsExactly("/*");
                assertThat(registration.getInitParameters().get("contentTypes"))
                    .isEqualTo("text/plain; application/json; application/hal+json; text/html");
                assertThat(registration.isAsyncSupported()).isFalse();
              });
    }

    @Test
    void should_normalizeBody_when_registeredFilterHandlesJson() throws Exception {
      var registration =
          new UnicodeConfiguration().nfcRequestFilterRegistration(new NfcRequestFilter());
      var filterConfig = new MockFilterConfig();
      registration.getInitParameters().forEach(filterConfig::addInitParameter);
      registration.getFilter().init(filterConfig);
      var request = new MockHttpServletRequest();
      request.setContentType("application/json");
      request.setCharacterEncoding(StandardCharsets.UTF_8.name());
      request.setContent("\"a\u0308\"".getBytes(StandardCharsets.UTF_8));
      var response = new MockHttpServletResponse();
      var chain = Mockito.mock(FilterChain.class);

      registration.getFilter().doFilter(request, response, chain);

      var captured = org.mockito.ArgumentCaptor.forClass(HttpServletRequest.class);
      Mockito.verify(chain).doFilter(captured.capture(), Mockito.eq(response));
      assertThat(
              new String(
                  captured.getValue().getInputStream().readAllBytes(), StandardCharsets.UTF_8))
          .isEqualTo("\"ä\"");
    }
  }
}
