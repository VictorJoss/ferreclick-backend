package com.victordev.ferreclickbackend.persistence.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Congela el contrato A-22: el identificador de la entidad Product se serializa
 * como {@code productId}, sin {@code producId} ni {@code id}.
 */
class ProductJsonContractTest {

    @Test
    @DisplayName("Product.id se serializa como productId (A-22)")
    void productIdIsSerializedAsProductId() {
        Product product = new Product("Martillo", "Descripción", 10.0);
        product.setId(7L);

        JsonNode json = new ObjectMapper().valueToTree(product);

        assertThat(json.has("productId")).isTrue();
        assertThat(json.get("productId").asLong()).isEqualTo(7L);
        assertThat(json.has("producId")).isFalse();
        assertThat(json.has("id")).isFalse();
    }
}
