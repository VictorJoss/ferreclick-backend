package com.victordev.ferreclickbackend.web.controller;

import com.victordev.ferreclickbackend.exceptions.product.ProductNotFoundException;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica T-21: una ruta no registrada responde 404 con el cuerpo de error común,
 * sin alterar los handlers de dominio ni las respuestas de éxito.
 */
@WebMvcTest(controllers = NotFoundRouteTest.ProbeController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {WebSecurity.class, JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Import(NotFoundRouteTest.ProbeController.class)
class NotFoundRouteTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Una ruta inexistente devuelve 404 con {status,message,timestamp}")
    void unknownRouteReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/definitely-not-here"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Una excepción de dominio sigue conservando su código heredado")
    void domainExceptionKeepsItsInheritedStatus() throws Exception {
        mockMvc.perform(get("/api/fail-probe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Producto inexistente"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @RestController
    static class ProbeController {

        @GetMapping("/api/probe")
        String probe() {
            return "ok";
        }

        @GetMapping("/api/fail-probe")
        String failProbe() {
            throw new ProductNotFoundException("Producto inexistente");
        }
    }
}
