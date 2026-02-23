package com.olh.vocablearning.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {
  private static final String BEARER_AUTH = "BearerAuth";
  private static final String SCHEME = "bearer";
  private static final String BEARER_FORMAT = "JWT";
  private static final String TITLE = "OLH Vocabulary Learning API Swagger";
  private static final String VERSION = "1.0";

  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
          .info(
                new Info().title(TITLE).version(VERSION)
          )
          .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
          .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                      .name(BEARER_AUTH)
                      .type(SecurityScheme.Type.HTTP)
                      .scheme(SCHEME)
                      .bearerFormat(BEARER_FORMAT)));
  }
}
