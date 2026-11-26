package com.example.swampertcg_backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI swampertcgOpenAPI() {

        return new OpenAPI()
            .info(new Info()
                .title("SwamperTCG API")
                .description("API REST con HATEOAS para la tienda SwamperTCG")
                .version("1.0.0"))

            .addSecurityItem(
                new SecurityRequirement()
                    .addList("bearerAuth")
            )

            .components(new Components()
                .addSecuritySchemes("bearerAuth",
                    new SecurityScheme()
                        .name("bearerAuth")
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                )
            );
    }
}