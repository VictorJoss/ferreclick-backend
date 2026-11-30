package com.victordev.ferreclickbackend.web.controller;

import com.victordev.ferreclickbackend.DTOs.api.cart.AddToCartRequest;
import com.victordev.ferreclickbackend.DTOs.api.cart.AddedToCartResponse;
import com.victordev.ferreclickbackend.DTOs.api.cart.CartResponse;
import com.victordev.ferreclickbackend.exceptions.cart.ActiveCartConflictException;
import com.victordev.ferreclickbackend.persistence.entity.CartItem;
import com.victordev.ferreclickbackend.persistence.entity.Product;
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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica el contrato HTTP de carrito: el error 409 autorizado por A-20 y el
 * identificador {@code productId} de v1 autorizado por A-22.
 */
@WebMvcTest(controllers = CartController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {WebSecurity.class, JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(authorities = {"cart:add-product", "cart:read", "cart:pay"})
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

    @Test
    @DisplayName("POST /api/cart/add-product expone productId y no producId (A-22)")
    void addProductToCartUsesProductId() throws Exception {
        when(cartService.addProductToCart(any(AddToCartRequest.class)))
                .thenReturn(AddedToCartResponse.builder().product(product()).quantity(2).build());

        mockMvc.perform(post("/api/cart/add-product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"productId\":7,\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.product.productId").value(7))
                .andExpect(jsonPath("$.product.producId").doesNotExist())
                .andExpect(jsonPath("$.product.id").doesNotExist())
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    @DisplayName("GET /api/cart/{userId} expone productId y no producId (A-22)")
    void getCartUsesProductId() throws Exception {
        CartItem item = new CartItem();
        item.setId(11L);
        item.setProduct(product());
        item.setQuantity(2);
        when(cartService.getCartByUserId(1L))
                .thenReturn(CartResponse.builder().cartItems(List.of(item)).build());

        mockMvc.perform(get("/api/cart/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartItems[0].product.productId").value(7))
                .andExpect(jsonPath("$.cartItems[0].product.producId").doesNotExist())
                .andExpect(jsonPath("$.cartItems[0].product.id").doesNotExist());
    }

    private Product product() {
        Product product = new Product("Martillo", "Descripción", 10.0);
        product.setId(7L);
        return product;
    }
}
