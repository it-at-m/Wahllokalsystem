package de.muenchen.oss.wahllokalsystem.authservice.configuration;

import de.muenchen.oss.wahllokalsystem.authservice.MicroServiceApplication;
import de.muenchen.oss.wahllokalsystem.authservice.TestConstants;
import de.muenchen.oss.wahllokalsystem.authservice.domain.Authority;
import de.muenchen.oss.wahllokalsystem.authservice.domain.AuthorityRepository;
import de.muenchen.oss.wahllokalsystem.authservice.domain.Permission;
import de.muenchen.oss.wahllokalsystem.authservice.domain.PermissionRepository;
import de.muenchen.oss.wahllokalsystem.authservice.domain.User;
import de.muenchen.oss.wahllokalsystem.authservice.domain.UserRepository;
import de.muenchen.oss.wahllokalsystem.authservice.domain.Wahlbezirksart;
import de.muenchen.oss.wahllokalsystem.authservice.service.ErrorMessageService;
import java.net.URI;
import java.net.http.HttpClient;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.val;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    classes = MicroServiceApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({TestConstants.SPRING_TEST_PROFILE, Profiles.DUMMY_CLIENTS})
class LdapConfigurationTest {

  private static final String WAHLTAG_ID = "WAHLTAG_ID";

  @Autowired UserRepository userRepository;

  @Autowired AuthorityRepository authorityRepository;

  @Autowired PermissionRepository permissionRepository;

  @Autowired RegisteredClientRepository registeredClientRepository;

  @Autowired TransactionTemplate transactionTemplate;

  @Autowired ObjectMapper objectMapper;

  @LocalServerPort int port;

  @Value("${service.config.oauth2.clients.wahllokalgui.id}")
  String wahllokalGui;

  RestTestClient restTestClient =
      RestTestClient.bindToServer(
              new JdkClientHttpRequestFactory(
                  HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build()))
          .build();

  @BeforeEach
  void setup() {
    authorityRepository.deleteAll();
    permissionRepository.deleteAll();
  }

  @AfterEach
  void teardown() {
    transactionTemplate.executeWithoutResult(
        status -> {
          authorityRepository.deleteAll();
          permissionRepository.deleteAll();
          userRepository.deleteUsersByWahltagID(WAHLTAG_ID);
        });
  }

  @Nested
  class WithEmbeddedLdapServer {

    final String EMBEDDED_LDAP_USER = "wls_all_bwb";
    final String EMBEDDED_LDAP_PASSWORD = "test";

    final Pattern csrfTokenPattern =
        Pattern.compile("<input .* id=\"csrf_token\".*\\r?\\n?.*value=\\\"(.*)\\\".*\\/>");
    final Pattern codePattern = Pattern.compile("code=(.*)");

    @Test
    void should_showErrorMessage_when_credentialsAreInvalid() throws Exception {
      val userWahlbezirkArt = Wahlbezirksart.BWB;

      transactionTemplate.executeWithoutResult(
          status -> {
            val savedPermission = permissionRepository.save(new Permission("permission"));
            val authorityToSave =
                new Authority(
                    "WLS_WAHLVORSTAND",
                    new HashSet<>(Set.of(savedPermission)),
                    Collections.emptySet());
            val authoritySaved = authorityRepository.save(authorityToSave);
            val userToSave =
                new User(
                    EMBEDDED_LDAP_USER,
                    null,
                    null,
                    true,
                    true,
                    WAHLTAG_ID,
                    null,
                    null,
                    null,
                    userWahlbezirkArt,
                    null,
                    new HashSet<>(Set.of(authoritySaved)),
                    null,
                    "");
            userRepository.save(userToSave);
          });

      val clientID = "wls";
      val clientSecret = "top-secret";
      transactionTemplate.executeWithoutResult(
          status -> {
            RegisteredClient oidcClient =
                RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId(clientID)
                    .clientSecret("{noop}" + clientSecret)
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                    .redirectUri("http://127.0.0.1:" + port + "/oauth2/code/sso")
                    .postLogoutRedirectUri("http://localhost:8080/")
                    .scope(OidcScopes.OPENID)
                    .clientSettings(
                        ClientSettings.builder().requireAuthorizationConsent(true).build())
                    .build();

            registeredClientRepository.save(oidcClient);
          });

      val redirectURI = "http%3A%2F%2F127.0.0.1%3A" + port + "%2Foauth2%2Fcode%2Fsso";

      // init request authorization
      val restrictedResourceResponse =
          restTestClient
              .get()
              .uri(
                  URI.create(
                      getHost()
                          + "/oauth2/authorize?"
                          + "response_type=code&client_id="
                          + clientID
                          + "&scope=openid&redirect_uri="
                          + redirectURI
                          + "&code_challenge=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA&code_challenge_method=S256"))
              .header(
                  HttpHeaders.ACCEPT,
                  "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8")
              .exchange()
              .returnResult(String.class);
      Assertions.assertThat(restrictedResourceResponse.getStatus()).isEqualTo(HttpStatus.FOUND);
      Assertions.assertThat(restrictedResourceResponse.getResponseHeaders().getLocation().getPath())
          .isEqualTo("/login");

      val restrictedResourceRequestSessionID = getSessionID(restrictedResourceResponse);

      // Get Form and extract csrfToken
      val formLoginResponse =
          restTestClient
              .get()
              .uri(getHost() + "/login")
              .header(HttpHeaders.COOKIE, restrictedResourceRequestSessionID)
              .exchange()
              .returnResult(String.class);
      Assertions.assertThat(formLoginResponse.getStatus()).isEqualTo(HttpStatus.OK);
      val csrfToken = getCsrfToken(formLoginResponse);

      // Login with user and get jSessionID
      val loginRequestBody =
          "username="
              + EMBEDDED_LDAP_USER
              + "&password="
              + EMBEDDED_LDAP_PASSWORD
              + "as"
              + "&_csrf="
              + csrfToken;
      restTestClient
          .post()
          .uri(getHost() + "/login")
          .contentType(MediaType.APPLICATION_FORM_URLENCODED)
          .header(HttpHeaders.COOKIE, restrictedResourceRequestSessionID)
          .header(HttpHeaders.REFERER, getHost() + "/login")
          .body(loginRequestBody)
          .exchange()
          .returnResult(String.class);

      val formLoginResponseAfterLoginFailure =
          restTestClient
              .get()
              .uri(getHost() + "/login?error")
              .header(HttpHeaders.COOKIE, restrictedResourceRequestSessionID)
              .exchange()
              .returnResult(String.class);

      Assertions.assertThat(formLoginResponseAfterLoginFailure.getResponseBody())
          .contains(ErrorMessageService.INVALID_USERNAME_OR_PASSWORD);
    }

    private String getHost() {
      return "http://localhost:" + port;
    }

    private String getSessionID(final EntityExchangeResult<?> response) {
      val setCookieHeader = response.getResponseHeaders().get("Set-Cookie");
      if (setCookieHeader == null) {
        return null;
      }
      val cookieHeader = setCookieHeader.get(0);
      if (cookieHeader == null) {
        return null;
      }
      return cookieHeader.substring(0, cookieHeader.indexOf(";"));
    }

    private String getCsrfToken(final EntityExchangeResult<String> response) {
      val csrfTokenMatcher = csrfTokenPattern.matcher(response.getResponseBody());
      Assertions.assertThat(csrfTokenMatcher.find()).isTrue();
      return csrfTokenMatcher.group(1);
    }
  }
}
