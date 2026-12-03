package de.muenchen.oss.wahllokalsystem.wls.common.openapi;

import static org.assertj.core.api.Assertions.assertThat;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class SwaggerConfigurationTest {

  @Test
  void should_configureOpenApi_when_applicationPropertiesAreProvided() {
    new ApplicationContextRunner()
        .withUserConfiguration(SwaggerConfiguration.class)
        .withPropertyValues("service.swagger.title=Example Service", "info.application.version=42")
        .run(
            context -> {
              var api = context.getBean(OpenAPI.class);
              assertThat(api.getInfo().getTitle()).isEqualTo("Example Service");
              assertThat(api.getInfo().getVersion()).isEqualTo("42");
              assertThat(api.getInfo().getContact()).isNull();
              assertThat(api.getComponents().getSecuritySchemes().get("bearerAuth").getType())
                  .isEqualTo(SecurityScheme.Type.HTTP);
              assertThat(api.getComponents().getSecuritySchemes().get("bearerAuth").getScheme())
                  .isEqualTo("bearer");
              assertThat(
                      api.getComponents().getSecuritySchemes().get("bearerAuth").getBearerFormat())
                  .isEqualTo("JWT");
              assertThat(api.getSecurity().getFirst()).containsKey("bearerAuth");
              assertThat(context.getBean(GroupedOpenApi.class).getGroup()).isEqualTo("public-apis");
            });
  }

  @Test
  void should_useApplicationName_when_titleIsAbsent() {
    new ApplicationContextRunner()
        .withUserConfiguration(SwaggerConfiguration.class)
        .withPropertyValues("info.application.name=Example")
        .run(
            context ->
                assertThat(context.getBean(OpenAPI.class).getInfo().getTitle())
                    .isEqualTo("Example"));
  }

  @Test
  void should_useDefaults_when_applicationPropertiesAreAbsent() {
    new ApplicationContextRunner()
        .withUserConfiguration(SwaggerConfiguration.class)
        .run(
            context -> {
              var info = context.getBean(OpenAPI.class).getInfo();
              assertThat(info.getTitle()).isEqualTo("WLS Service");
              assertThat(info.getVersion()).isEqualTo("unknown");
            });
  }
}
