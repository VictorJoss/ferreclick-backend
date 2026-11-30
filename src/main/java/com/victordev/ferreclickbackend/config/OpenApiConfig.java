package com.victordev.ferreclickbackend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI para las superficies v1 y V2.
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
                        .version("v1+v2")
                        .description("v1 (/api): contrato heredado con productId (A-22), códigos y formatos de éxito "
                                + "existentes y paginación estable. V2 (/api/v2): envelope {data}, paginación "
                                + "PagedModel, identificador id y códigos 201/200/204. En ambas superficies los "
                                + "errores conservan {status, message, timestamp} y los endpoints protegidos "
                                + "esperan Authorization: Bearer <JWT>."))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
