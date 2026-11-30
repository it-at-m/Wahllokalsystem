package de.muenchen.oss.wahllokalsystem.wls.common.web;

import static java.util.Objects.requireNonNull;
import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.wahllokalsystem.wls.common.web.nfcconverter.NfcRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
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

      requireNonNull(registration.getFilter()).doFilter(request, response, chain);

      assertThat(registration.getUrlPatterns()).containsExactly("/*");
      assertThat(response.getHeader(HttpHeaders.CACHE_CONTROL))
          .isEqualTo("no-cache, no-store, must-revalidate");
      Mockito.verify(chain).doFilter(request, response);
    }

    @Test
    void should_preserveCacheControlHeader_when_headerIsPresent() throws Exception {
      var response = new MockHttpServletResponse();
      response.setHeader(HttpHeaders.CACHE_CONTROL, "public");

      requireNonNull(new CacheControlConfiguration().cacheControlFilter().getFilter())
          .doFilter(new MockHttpServletRequest(), response, Mockito.mock(FilterChain.class));

      assertThat(response.getHeader(HttpHeaders.CACHE_CONTROL)).isEqualTo("public");
    }
  }

  @Nested
  class ForwardedHeaders {
    @Test
    void should_registerFilter_when_configurationIsCreated() {
      var registration = new ForwardedHeaderConfiguration().forwardedHeaderFilter(false);
      assertThat(registration.getFilter()).isInstanceOf(ForwardedHeaderFilter.class);
      assertThat(registration.getUrlPatterns()).containsExactly("/*");
    }

    @Test
    void should_useXForwardedHeadersAndPrefix_when_noFormatIsConfigured() {
      new ApplicationContextRunner()
          .withUserConfiguration(ForwardedHeaderConfiguration.class)
          .run(
              context -> {
                var request = new MockHttpServletRequest("GET", "/resource");
                request.addHeader("Forwarded", "proto=http;host=ignored.example");
                request.addHeader("X-Forwarded-Proto", "https");
                request.addHeader("X-Forwarded-Host", "example.org");
                request.addHeader("X-Forwarded-Prefix", "/proxy");
                var captured = new AtomicReference<HttpServletRequest>();

                requireNonNull(context.getBean(FilterRegistrationBean.class).getFilter())
                    .doFilter(
                        request,
                        new MockHttpServletResponse(),
                        (filtered, ignored) -> captured.set((HttpServletRequest) filtered));

                assertThat(captured.get().getScheme()).isEqualTo("https");
                assertThat(captured.get().getServerName()).isEqualTo("example.org");
                assertThat(captured.get().getContextPath()).isEqualTo("/proxy");
              });
    }

    @Test
    void should_useStandardForwardedHeaderAndPrefix_when_configured() {
      new ApplicationContextRunner()
          .withUserConfiguration(ForwardedHeaderConfiguration.class)
          .withPropertyValues("service.config.forwarded.use-standard-header=true")
          .run(
              context -> {
                var request = new MockHttpServletRequest("GET", "/resource");
                request.addHeader("Forwarded", "proto=https;host=standard.example");
                request.addHeader("X-Forwarded-Host", "ignored.example");
                request.addHeader("X-Forwarded-Prefix", "/proxy");
                var captured = new AtomicReference<HttpServletRequest>();

                requireNonNull(context.getBean(FilterRegistrationBean.class).getFilter())
                    .doFilter(
                        request,
                        new MockHttpServletResponse(),
                        (filtered, ignored) -> captured.set((HttpServletRequest) filtered));

                assertThat(captured.get().getScheme()).isEqualTo("https");
                assertThat(captured.get().getServerName()).isEqualTo("standard.example");
                assertThat(captured.get().getContextPath()).isEqualTo("/proxy");
              });
    }

    @Test
    void should_applyXForwardedHeaders_when_standardHeaderIsAbsent() throws Exception {
      var request = new MockHttpServletRequest("GET", "/resource");
      request.addHeader("X-Forwarded-Proto", "https");
      request.addHeader("X-Forwarded-Host", "example.org");
      request.addHeader("X-Forwarded-Port", "8443");
      var captured = new AtomicReference<HttpServletRequest>();

      requireNonNull(new ForwardedHeaderConfiguration().forwardedHeaderFilter(false).getFilter())
          .doFilter(
              request,
              new MockHttpServletResponse(),
              (filtered, ignored) -> captured.set((HttpServletRequest) filtered));

      assertThat(captured.get().getScheme()).isEqualTo("https");
      assertThat(captured.get().getServerName()).isEqualTo("example.org");
      assertThat(captured.get().getServerPort()).isEqualTo(8443);
    }

    @Test
    void should_returnBadRequest_when_forwardedPortIsInvalid() throws Exception {
      var request = new MockHttpServletRequest("GET", "/resource");
      request.addHeader("X-Forwarded-Port", "invalid");
      var response = new MockHttpServletResponse();
      var chain = Mockito.mock(FilterChain.class);

      requireNonNull(new ForwardedHeaderConfiguration().forwardedHeaderFilter(false).getFilter())
          .doFilter(request, response, chain);

      assertThat(response.getStatus()).isEqualTo(400);
      Mockito.verifyNoInteractions(chain);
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
      var filter = requireNonNull(registration.getFilter());
      filter.init(filterConfig);
      var request = new MockHttpServletRequest();
      request.setContentType("application/json");
      request.setCharacterEncoding(StandardCharsets.UTF_8.name());
      request.setContent("\"a\u0308\"".getBytes(StandardCharsets.UTF_8));
      var response = new MockHttpServletResponse();
      var chain = Mockito.mock(FilterChain.class);

      filter.doFilter(request, response, chain);

      var captured = org.mockito.ArgumentCaptor.forClass(HttpServletRequest.class);
      Mockito.verify(chain).doFilter(captured.capture(), Mockito.eq(response));
      assertThat(
              new String(
                  captured.getValue().getInputStream().readAllBytes(), StandardCharsets.UTF_8))
          .isEqualTo("\"ä\"");
    }
  }
}
