package com.victordev.ferreclickbackend.web.controller;

import com.victordev.ferreclickbackend.security.WebSecurity;
import com.victordev.ferreclickbackend.web.filter.JwtAuthenticationFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica T-21 con el perfil prod: las rutas no registradas, incluidos los endpoints
 * de métricas de archivos retirados por A-08, dejan de parecer un fallo interno.
 */
@WebMvcTest(controllers = ProdNotFoundRouteTest.ProbeController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {WebSecurity.class, JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("prod")
@TestPropertySource(properties = "app.cors.allowed-origins=http://localhost:4200")
@Import(ProdNotFoundRouteTest.ProbeController.class)
class ProdNotFoundRouteTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("En prod una ruta inexistente devuelve 404 con el cuerpo estándar")
    void unknownRouteReturnsNotFoundInProd() throws Exception {
        mockMvc.perform(get("/api/definitely-not-here"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("En prod /api/contar-lineas no está registrada y devuelve 404")
    void fileMetricsRouteReturnsNotFoundInProd() throws Exception {
        mockMvc.perform(get("/api/contar-lineas"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @RestController
    static class ProbeController {

        @GetMapping("/api/probe")
        String probe() {
            return "ok";
        }
    }
}
