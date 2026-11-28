package com.victordev.ferreclickbackend.web.controller;

import com.victordev.ferreclickbackend.service.FileService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que los endpoints de conteo de líneas solo existan en los perfiles previstos.
 * No necesita MySQL ni Cloudinary porque no arranca el contexto completo de la aplicación.
 */
class FileControllerProfileTest {

    @Test
    @DisplayName("FileController se registra en los perfiles dev y metrics")
    void registersControllerForDevAndMetrics() {
        assertControllerPresent("dev");
        assertControllerPresent("metrics");
    }

    @Test
    @DisplayName("FileController no se registra en prod ni en test")
    void doesNotRegisterControllerForProdAndTest() {
        assertControllerAbsent("prod");
        assertControllerAbsent("test");
    }

    private void assertControllerPresent(String profile) {
        contextRunner(profile).run(context -> assertThat(context).hasSingleBean(FileController.class));
    }

    private void assertControllerAbsent(String profile) {
        contextRunner(profile).run(context -> assertThat(context).doesNotHaveBean(FileController.class));
    }

    private ApplicationContextRunner contextRunner(String profile) {
        return new ApplicationContextRunner()
                .withUserConfiguration(TestConfiguration.class)
                .withPropertyValues(
                        "my.java.folder.path=target/test-classes",
                        "my.front.folder.path=target/test-classes"
                )
                .withInitializer(context -> context.getEnvironment().setActiveProfiles(profile));
    }

    @Configuration(proxyBeanMethods = false)
    @Import(FileController.class)
    static class TestConfiguration {

        @Bean
        FileService fileService() {
            return new FileService();
        }
    }
}
