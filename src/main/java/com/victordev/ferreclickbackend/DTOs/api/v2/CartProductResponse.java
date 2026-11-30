package com.victordev.ferreclickbackend.DTOs.api.v2;

import com.victordev.ferreclickbackend.persistence.entity.Product;

/**
 * Producto incluido en las respuestas de carrito del contrato V2.
 * La entidad {@link Product} serializa su identificador como {@code productId}
 * en v1 (A-22), por lo que V2 usa este DTO para exponerlo como {@code id}.
 */
public record CartProductResponse(
        Long id,
        String name,
        String description,
        String image,
        Double price) {

    /**
     * Construye la representación V2 de un producto persistido.
     *
     * @param product producto de la entidad.
     * @return representación V2 del producto.
     */
    public static CartProductResponse from(Product product) {
        return new CartProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getImage(),
                product.getPrice());
    }
}
