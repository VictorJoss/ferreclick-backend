package com.victordev.ferreclickbackend.DTOs.api.v2;

import com.victordev.ferreclickbackend.DTOs.api.cart.AddedToCartResponse;

/**
 * Respuesta del contrato V2 al añadir un producto al carrito.
 */
public record AddedToCartResponseV2(CartProductResponse product, int quantity) {

    /**
     * Convierte la respuesta heredada del servicio a la forma V2.
     *
     * @param response respuesta del servicio.
     * @return respuesta V2 del producto añadido.
     */
    public static AddedToCartResponseV2 from(AddedToCartResponse response) {
        return new AddedToCartResponseV2(
                CartProductResponse.from(response.getProduct()),
                response.getQuantity());
    }
}
