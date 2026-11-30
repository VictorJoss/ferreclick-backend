package com.victordev.ferreclickbackend.DTOs.api.v2;

import com.victordev.ferreclickbackend.persistence.entity.CartItem;

/**
 * Ítem de carrito devuelto por el contrato V2.
 */
public record CartItemResponse(
        Long id,
        CartProductResponse product,
        int quantity) {

    /**
     * Construye la representación V2 de un ítem persistido.
     *
     * @param item ítem de la entidad.
     * @return representación V2 del ítem.
     */
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                CartProductResponse.from(item.getProduct()),
                item.getQuantity());
    }
}
