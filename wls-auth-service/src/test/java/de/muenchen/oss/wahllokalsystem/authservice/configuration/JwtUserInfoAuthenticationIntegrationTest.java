package de.muenchen.oss.wahllokalsystem.authservice.configuration;

import static de.muenchen.oss.wahllokalsystem.authservice.TestConstants.SPRING_TEST_PROFILE;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.muenchen.oss.wahllokalsystem.authservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.authservice.service.UserService;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = MicroServiceApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles(profiles = {SPRING_TEST_PROFILE, Profiles.DUMMY_CLIENTS})
class JwtUserInfoAuthenticationIntegrationTest {

  @Autowired MockMvc api;

  @MockitoBean JwtDecoder jwtDecoder;

  @MockitoBean UserService userService;

  @Nested
  class BearerTokenAuthentication {

    @Test
    void should_allowAccess_when_userServiceReturnsRequiredAuthority() throws Exception {
      val jwt = Jwt.withTokenValue("token").header("alg", "none").subject("admin").build();
      Mockito.when(jwtDecoder.decode("token")).thenReturn(jwt);
      Mockito.when(userService.getUserDetails("admin"))
          .thenReturn(
              User.withUsername("admin")
                  .password("password")
                  .authorities("ROLE_ADMIN_ADMIN")
                  .build());

      api.perform(
              post("/user/target/unlock")
                  .with(csrf())
                  .header(HttpHeaders.AUTHORIZATION, "Bearer token"))
          .andExpect(status().isOk());

      Mockito.verify(userService).getUserDetails("admin");
      Mockito.verify(userService).resetFailAttempts("target");
    }

    @Test
    void should_denyAccess_when_userServiceDoesNotReturnRequiredAuthority() throws Exception {
      val jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user").build();
      Mockito.when(jwtDecoder.decode("token")).thenReturn(jwt);
      Mockito.when(userService.getUserDetails("user"))
          .thenReturn(
              User.withUsername("user").password("password").authorities("ROLE_USER").build());

      val response =
          api.perform(
                  post("/user/target/unlock")
                      .with(csrf())
                      .header(HttpHeaders.AUTHORIZATION, "Bearer token"))
              .andExpect(status().isInternalServerError())
              .andReturn();

      Assertions.assertThat(response.getResolvedException())
          .isInstanceOf(AccessDeniedException.class);
      Mockito.verify(userService).getUserDetails("user");
      Mockito.verify(userService, Mockito.never()).resetFailAttempts(Mockito.anyString());
    }
  }
}
