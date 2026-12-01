/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.eaiservice;

import de.muenchen.oss.wahllokalsystem.wls.common.openapi.SwaggerConfiguration;
import de.muenchen.oss.wahllokalsystem.wls.common.security.configuration.NoSecurityConfiguration;
import de.muenchen.oss.wahllokalsystem.wls.common.security.configuration.SecurityConfiguration;
import de.muenchen.oss.wahllokalsystem.wls.common.web.CacheControlConfiguration;
import de.muenchen.oss.wahllokalsystem.wls.common.web.ForwardedHeaderConfiguration;
import de.muenchen.oss.wahllokalsystem.wls.common.web.UnicodeConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Application class for starting the micro-service. */
@EntityScan(
    basePackages = {
      "org.springframework.data.jpa.convert.threeten",
      "de.muenchen.oss.wahllokalsystem.eaiservice"
    })
@EnableJpaRepositories(basePackages = {"de.muenchen.oss.wahllokalsystem.eaiservice"})
@Import({
  CacheControlConfiguration.class,
  ForwardedHeaderConfiguration.class,
  UnicodeConfiguration.class,
  SecurityConfiguration.class,
  NoSecurityConfiguration.class,
  SwaggerConfiguration.class
})
@SpringBootApplication(
    scanBasePackages = {
      "org.springframework.data.jpa.convert.threeten",
      "de.muenchen.oss.wahllokalsystem.eaiservice",
      "de.muenchen.oss.wahllokalsystem.wls.common.exception",
      "de.muenchen.oss.wahllokalsystem.wls.common.security.filter",
      "de.muenchen.oss.wahllokalsystem.wls.common.swagger"
    })
public class MicroServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(MicroServiceApplication.class, args);
  }
}
