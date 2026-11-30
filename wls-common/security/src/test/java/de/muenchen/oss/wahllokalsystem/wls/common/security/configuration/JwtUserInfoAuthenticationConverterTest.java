package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class JwtUserInfoAuthenticationConverterTest {
  @Test
  void should_createAuthenticationWithRetrievedAuthorities_when_jwtIsConverted() {
    var retriever = mock(UserInfoAuthoritiesRetriever.class);
    var jwt = mock(Jwt.class);
    var authorities = List.of(new SimpleGrantedAuthority("authority"));
    when(retriever.loadAuthorities(jwt)).thenReturn(authorities);

    var result = new JwtUserInfoAuthenticationConverter(retriever).convert(jwt);

    assertThat(result).isInstanceOf(JwtAuthenticationToken.class);
    assertThat(result.getPrincipal()).isSameAs(jwt);
    assertThat(result.getAuthorities()).containsExactlyElementsOf(authorities);
  }
}
