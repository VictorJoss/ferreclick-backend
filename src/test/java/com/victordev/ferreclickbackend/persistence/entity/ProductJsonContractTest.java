package com.victordev.ferreclickbackend.persistence.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Congela la particularidad del contrato introducida en el commit 2b02669: el identificador
 * de la entidad Product se serializa como {@code producId}, no como {@code id}.
 */
class ProductJsonContractTest {

    @Test
    @DisplayName("Product.id se serializa como producId")
    void productIdIsSerializedAsProducId() {
        Product product = new Product("Martillo", "Descripción", 10.0);
        product.setId(7L);

        JsonNode json = new ObjectMapper().valueToTree(product);

        assertThat(json.has("producId")).isTrue();
        assertThat(json.get("producId").asLong()).isEqualTo(7L);
        assertThat(json.has("id")).isFalse();
    }
}
