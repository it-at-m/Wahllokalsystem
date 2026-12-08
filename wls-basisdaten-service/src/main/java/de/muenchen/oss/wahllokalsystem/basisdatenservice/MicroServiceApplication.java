/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2024
 */
package de.muenchen.oss.wahllokalsystem.basisdatenservice;

import de.muenchen.oss.wahllokalsystem.wls.common.security.configuration.NoSecurityConfiguration;
import de.muenchen.oss.wahllokalsystem.wls.common.security.configuration.SecurityConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Application class for starting the micro-service. */
@EntityScan(
    basePackages = {
      "org.springframework.data.jpa.convert.threeten",
      "de.muenchen.oss.wahllokalsystem.basisdatenservice"
    })
@EnableJpaRepositories(basePackages = {"de.muenchen.oss.wahllokalsystem.basisdatenservice"})
@SpringBootApplication
@ComponentScan(
    basePackages = {
      "org.springframework.data.jpa.convert.threeten",
      "de.muenchen.oss.wahllokalsystem.basisdatenservice",
      "de.muenchen.oss.wahllokalsystem.wls.common.exception",
      "de.muenchen.oss.wahllokalsystem.wls.common.security",
      "de.muenchen.oss.wahllokalsystem.wls.common.openapi",
      "de.muenchen.oss.wahllokalsystem.wls.common.web"
    },
    // The shared security configurations are not annotated as components.
    includeFilters =
        @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE,
            classes = {SecurityConfiguration.class, NoSecurityConfiguration.class}))
public class MicroServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(MicroServiceApplication.class, args);
  }
}
