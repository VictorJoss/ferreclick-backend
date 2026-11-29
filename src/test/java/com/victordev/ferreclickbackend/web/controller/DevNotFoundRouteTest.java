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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica T-21 con el perfil dev: el mapeo a 404 no depende del entorno.
 */
@WebMvcTest(controllers = DevNotFoundRouteTest.ProbeController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {WebSecurity.class, JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("dev")
@Import(DevNotFoundRouteTest.ProbeController.class)
class DevNotFoundRouteTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("En dev una ruta inexistente devuelve 404 con el cuerpo estándar")
    void unknownRouteReturnsNotFoundInDev() throws Exception {
        mockMvc.perform(get("/api/definitely-not-here"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("No handler found for the requested path"))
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
