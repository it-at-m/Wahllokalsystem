package de.muenchen.oss.wahllokalsystem.wls.common.security.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@ExtendWith(MockitoExtension.class)
class JwtUserInfoAuthenticationConverterTest {
  @Mock private UserInfoAuthoritiesRetriever retriever;
  @Mock private Jwt jwt;
  @InjectMocks private JwtUserInfoAuthenticationConverter unitUnderTest;

  @Test
  void should_createAuthenticationWithRetrievedAuthorities_when_jwtIsConverted() {
    var authorities = List.of(new SimpleGrantedAuthority("authority"));
    when(retriever.loadAuthorities(jwt)).thenReturn(authorities);

    var result = unitUnderTest.convert(jwt);

    assertNotNull(result);
    assertThat(result).isInstanceOf(JwtAuthenticationToken.class);
    assertThat(result.getPrincipal()).isSameAs(jwt);
    assertThat(result.getAuthorities()).containsExactlyElementsOf(authorities);
  }
}
