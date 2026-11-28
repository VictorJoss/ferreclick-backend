package com.victordev.ferreclickbackend.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Configuración CORS de la API según la decisión A-18.
 */
@Configuration
@EnableConfigurationProperties(CorsProperties.class)
public class CorsConfig {

    private static final String PROD_PROFILE = "prod";
    private static final String WILDCARD = "*";

    private final CorsProperties properties;
    private final Environment environment;

    public CorsConfig(CorsProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    /**
     * Registra CORS para todas las rutas con los orígenes configurados.
     *
     * @return configurador CORS usado por Spring MVC.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        List<String> allowedOrigins = validateAndNormalizeOrigins();

        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins(allowedOrigins.toArray(String[]::new))
                        .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH")
                        .allowedHeaders("Authorization", "Content-Type")
                        .exposedHeaders("Location")
                        .allowCredentials(false);
            }
        };
    }

    private List<String> validateAndNormalizeOrigins() {
        List<String> configured = properties.getAllowedOrigins();
        List<String> origins = configured == null
                ? List.of()
                : configured.stream()
                        .map(String::trim)
                        .filter(StringUtils::hasText)
                        .toList();

        if (origins.isEmpty()) {
            throw new IllegalStateException("CORS_ALLOWED_ORIGINS must define at least one origin");
        }

        if (isProd() && origins.contains(WILDCARD)) {
            throw new IllegalStateException("CORS_ALLOWED_ORIGINS cannot contain '*' in prod");
        }

        return origins;
    }

    private boolean isProd() {
        return environment.acceptsProfiles(Profiles.of(PROD_PROFILE));
    }
}
