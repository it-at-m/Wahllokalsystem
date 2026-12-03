package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

class AdditionalPublicEndpointsTest {

  @Test
  void should_keepImmutableCopy_when_matchersAreProvided() {
    RequestMatcher matcher = PathPatternRequestMatcher.withDefaults().matcher("/public/**");
    List<RequestMatcher> matchers = new ArrayList<>(List.of(matcher));
    AdditionalPublicEndpoints endpoints = new AdditionalPublicEndpoints(matchers);

    matchers.clear();

    assertThat(endpoints.requestMatchers()).containsExactly(matcher);
    assertThatExceptionOfType(UnsupportedOperationException.class)
        .isThrownBy(() -> endpoints.requestMatchers().clear());
  }

  @Test
  void should_rejectNullMatchers_when_listIsProvided() {
    assertThatExceptionOfType(NullPointerException.class)
        .isThrownBy(() -> new AdditionalPublicEndpoints(null));
  }
}
