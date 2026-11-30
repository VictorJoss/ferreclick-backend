package com.victordev.ferreclickbackend.DTOs.api.v2;

import com.victordev.ferreclickbackend.DTOs.api.cart.CartResponse;

import java.util.List;

/**
 * Carrito devuelto por el contrato V2, sin serializar entidades JPA.
 */
public record CartResponseV2(List<CartItemResponse> cartItems) {

    /**
     * Convierte la respuesta heredada del servicio a la forma V2.
     *
     * @param response respuesta del servicio.
     * @return carrito con productos representados con {@code id}.
     */
    public static CartResponseV2 from(CartResponse response) {
        List<CartItemResponse> items = response.getCartItems().stream()
                .map(CartItemResponse::from)
                .toList();
        return new CartResponseV2(items);
    }
}
