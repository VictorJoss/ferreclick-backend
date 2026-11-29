package com.victordev.ferreclickbackend.web.controller;

import com.victordev.ferreclickbackend.exceptions.cart.ActiveCartConflictException;
import com.victordev.ferreclickbackend.security.WebSecurity;
import com.victordev.ferreclickbackend.service.ICartService;
import com.victordev.ferreclickbackend.web.filter.JwtAuthenticationFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica el contrato HTTP autorizado por A-20: un segundo carrito activo responde 409
 * con el cuerpo de error común, sin alterar el resto de endpoints de carrito.
 */
@WebMvcTest(controllers = CartController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {WebSecurity.class, JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(authorities = {"cart:pay"})
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ICartService cartService;

    @Test
    @DisplayName("POST /api/cart/pay/{userId} devuelve 409 si ya existe un carrito activo")
    void payCartReturnsConflictWhenActiveCartAlreadyExists() throws Exception {
        doThrow(new ActiveCartConflictException("User already has an active cart."))
                .when(cartService).processPaymentCart(1L);

        mockMvc.perform(post("/api/cart/pay/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("User already has an active cart."))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
