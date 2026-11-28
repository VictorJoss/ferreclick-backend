package com.victordev.ferreclickbackend.DTOs.api;

import com.victordev.ferreclickbackend.DTOs.api.cart.AddToCartRequest;
import com.victordev.ferreclickbackend.DTOs.api.product.ProductBody;
import com.victordev.ferreclickbackend.DTOs.api.product.UpdateProductBody;
import com.victordev.ferreclickbackend.DTOs.api.productCategory.ProductCategoryBody;
import com.victordev.ferreclickbackend.DTOs.api.user.RegistrationBody;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Caracteriza las restricciones Bean Validation vigentes en los DTOs de entrada.
 */
class DtoValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    @DisplayName("RegistrationBody exige nombre, usuario, email, contraseña con letra y dígito, y rol")
    void registrationBodyConstraints() {
        assertThat(validator.validate(validRegistration())).isEmpty();

        RegistrationBody invalid = validRegistration();
        invalid.setName("  ");
        invalid.setUsername("ab");
        invalid.setEmail("no-es-email");
        invalid.setPassword("corta");
        invalid.setRole(null);

        assertThat(violationPaths(validator.validate(invalid)))
                .contains("name", "username", "email", "password", "role");
    }

    @Test
    @DisplayName("AddToCartRequest exige ids y cantidad positivos")
    void addToCartRequestConstraints() {
        AddToCartRequest valid = new AddToCartRequest();
        valid.setUserId(1L);
        valid.setProductId(2L);
        valid.setQuantity(3);
        assertThat(validator.validate(valid)).isEmpty();

        AddToCartRequest invalid = new AddToCartRequest();
        invalid.setUserId(0L);
        invalid.setProductId(0L);
        invalid.setQuantity(0);
        assertThat(violationPaths(validator.validate(invalid)))
                .contains("userId", "productId", "quantity");
    }

    @Test
    @DisplayName("ProductBody exige imagen, categorías no vacías y precio positivo")
    void productBodyConstraints() {
        assertThat(validator.validate(validProductBody())).isEmpty();

        ProductBody invalid = new ProductBody();
        invalid.setName(" ");
        invalid.setDescription("x".repeat(256));
        invalid.setPrice(0.0);
        assertThat(violationPaths(validator.validate(invalid)))
                .contains("name", "description", "image", "price", "categoryIds");
    }

    @Test
    @DisplayName("UpdateProductBody admite image ausente pero exige id positivo y categorías")
    void updateProductBodyConstraints() {
        UpdateProductBody valid = new UpdateProductBody();
        valid.setId(1L);
        valid.setName("Martillo");
        valid.setDescription("Descripción");
        valid.setPrice(10.0);
        valid.setCategoryIds(List.of(1L));
        assertThat(validator.validate(valid)).isEmpty();

        UpdateProductBody invalid = new UpdateProductBody();
        invalid.setName("Martillo");
        invalid.setDescription("Descripción");
        invalid.setPrice(10.0);
        invalid.setCategoryIds(List.of());
        assertThat(violationPaths(validator.validate(invalid))).contains("id", "categoryIds");
    }

    @Test
    @DisplayName("ProductCategoryBody permite id nulo pero exige nombre y descripción")
    void productCategoryBodyConstraints() {
        ProductCategoryBody valid = new ProductCategoryBody();
        valid.setName("Herramientas");
        valid.setDescription("Descripción");
        assertThat(validator.validate(valid)).isEmpty();

        ProductCategoryBody invalid = new ProductCategoryBody();
        invalid.setId(-1L);
        assertThat(violationPaths(validator.validate(invalid)))
                .contains("id", "name", "description");
    }

    private RegistrationBody validRegistration() {
        RegistrationBody body = new RegistrationBody();
        body.setName("Nuevo");
        body.setUsername("nuevo123");
        body.setEmail("nuevo@example.com");
        body.setPassword("Password1");
        body.setRole("CUSTOMER");
        return body;
    }

    private ProductBody validProductBody() {
        ProductBody body = new ProductBody();
        body.setName("Martillo");
        body.setDescription("Descripción");
        body.setImage(new MockMultipartFile("image", "martillo.png", "image/png", new byte[]{1}));
        body.setPrice(10.0);
        body.setCategoryIds(List.of(1L));
        return body;
    }

    private Set<String> violationPaths(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
