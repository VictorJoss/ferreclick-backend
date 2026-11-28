package com.victordev.ferreclickbackend.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.victordev.ferreclickbackend.DTOs.api.user.RegistrationBody;
import com.victordev.ferreclickbackend.persistence.entity.User;
import com.victordev.ferreclickbackend.persistence.repository.UserRepository;
import com.victordev.ferreclickbackend.service.ICloudinaryService;
import com.victordev.ferreclickbackend.service.IUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Confirma la decisión A-09: el logout limpia el contexto local pero no revoca el JWT,
 * que sigue autorizando peticiones hasta su expiración.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LogoutJwtReuseTest {

    @MockBean
    private ICloudinaryService cloudinaryService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IUserService userService;

    @Autowired
    private UserRepository userRepository;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("El JWT emitido sigue autorizando una petición protegida después del logout")
    void issuedJwtStillAuthorizesAfterLogout() throws Exception {
        userService.registerUser(registration());
        User user = userRepository.findByUsernameIgnoreCase("logout-customer").orElseThrow();

        String jwt = login();

        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/user/{userId}", user.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("logout-customer"));
    }

    private String login() throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"logout-customer@example.com\","
                                + "\"password\":\"Password1\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(body).get("jwt").asText();
    }

    private RegistrationBody registration() {
        RegistrationBody body = new RegistrationBody();
        body.setName("Logout");
        body.setUsername("logout-customer");
        body.setEmail("logout-customer@example.com");
        body.setPassword("Password1");
        body.setRole("CUSTOMER");
        return body;
    }
}
