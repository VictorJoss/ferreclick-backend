package com.victordev.ferreclickbackend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI para el contrato v1 existente.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    /**
     * Publica la documentación de la API y el esquema JWT Bearer.
     *
     * @return definición OpenAPI usada por springdoc.
     */
    @Bean
    public OpenAPI ferreclickOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ferreclick API")
                        .version("v1")
                        .description("Contrato v1: se conservan producId, los códigos y formatos de éxito "
                                + "existentes, la serialización directa de páginas y los errores "
                                + "{status, message, timestamp}. Los endpoints protegidos esperan "
                                + "Authorization: Bearer <JWT>."))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
