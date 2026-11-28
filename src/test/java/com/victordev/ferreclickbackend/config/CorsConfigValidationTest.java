package com.victordev.ferreclickbackend.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica las reglas de arranque de CORS de la decisión A-18 sin levantar la aplicación completa.
 */
class CorsConfigValidationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(CorsConfig.class);

    @Test
    @DisplayName("Falla si no hay orígenes configurados")
    void failsWithoutConfiguredOrigins() {
        contextRunner.run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                    .hasRootCauseInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("at least one origin");
        });
    }

    @Test
    @DisplayName("Prod rechaza el comodín en CORS_ALLOWED_ORIGINS")
    void rejectsWildcardInProd() {
        contextRunner
                .withPropertyValues("app.cors.allowed-origins=*")
                .withInitializer(context -> context.getEnvironment().setActiveProfiles("prod"))
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasRootCauseInstanceOf(IllegalStateException.class)
                            .hasMessageContaining("'*' in prod");
                });
    }

    @Test
    @DisplayName("Acepta una lista de orígenes separada por comas")
    void acceptsCommaSeparatedOrigins() {
        contextRunner
                .withPropertyValues(
                        "app.cors.allowed-origins=https://one.example.com, https://two.example.com")
                .run(context -> assertThat(context).hasSingleBean(WebMvcConfigurer.class));
    }
}
