package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.DTOs.api.user.UserDto;
import com.victordev.ferreclickbackend.security.WebSecurity;
import com.victordev.ferreclickbackend.service.ICloudinaryService;
import com.victordev.ferreclickbackend.service.IUserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Congela la autorización efectiva de la lectura de usuarios en v1 y V2.
 *
 * <p>La regla vive en {@link WebSecurity}, no en {@code @PreAuthorize}, por lo que
 * {@code ApiV2AuthorizationParityTest} no la cubre. Sin esta prueba, una futura
 * edición del matcher podría dejar {@code /api/v2/user/{userId}} público mientras
 * v1 sigue protegido.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserReadAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IUserService userService;
    @MockBean
    private ICloudinaryService cloudinaryService;

    @Test
    @DisplayName("GET /api/user/{id} sigue exigiendo user:read en v1")
    void v1UserReadRequiresAuthority() throws Exception {
        mockMvc.perform(get("/api/user/1"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(authorities = "user:read")
    @DisplayName("GET /api/user/{id} devuelve 200 con user:read en v1")
    void v1UserReadWithAuthorityReturnsUser() throws Exception {
        when(userService.getUser(1L)).thenReturn(userDto());

        mockMvc.perform(get("/api/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("cliente"));
    }

    @Test
    @DisplayName("GET /api/v2/user/{id} exige la misma autoridad user:read que v1")
    void v2UserReadRequiresAuthority() throws Exception {
        mockMvc.perform(get("/api/v2/user/1"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(authorities = "user:read")
    @DisplayName("GET /api/v2/user/{id} devuelve 200 con user:read y envelope data")
    void v2UserReadWithAuthorityReturnsEnvelopedUser() throws Exception {
        when(userService.getUser(1L)).thenReturn(userDto());

        mockMvc.perform(get("/api/v2/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("cliente"));
    }

    private static UserDto userDto() {
        return UserDto.builder()
                .name("Cliente")
                .username("cliente")
                .email("cliente@example.com")
                .role("CUSTOMER")
                .build();
    }
}
