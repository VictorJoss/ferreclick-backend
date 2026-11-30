package com.victordev.ferreclickbackend.config;

import com.victordev.ferreclickbackend.service.ICloudinaryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica A-19 y T-20: Swagger/OpenAPI es público, describe Bearer JWT y distingue v1 de V2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiAvailabilityTest {

    @MockBean
    private ICloudinaryService cloudinaryService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("/v3/api-docs es público, lista v1 y V2 y define el esquema Bearer JWT")
    void apiDocsArePublicAndDescribeBearerAuth() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.version").value("v1+v2"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
                .andExpect(jsonPath("$.paths['/api/auth/login']").exists())
                .andExpect(jsonPath("$.paths['/api/products']").exists())
                .andExpect(jsonPath("$.paths['/api/analytics/monthly-revenue']").exists())
                .andExpect(jsonPath("$.paths['/api/v2/auth/login']").exists())
                .andExpect(jsonPath("$.paths['/api/v2/products']").exists())
                .andExpect(jsonPath("$.paths['/api/v2/cart/pay/{userId}']").exists());
    }

    @Test
    @DisplayName("/swagger-ui/index.html es accesible sin autenticación")
    void swaggerUiIsPublic() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("swagger-ui")));
    }
}
