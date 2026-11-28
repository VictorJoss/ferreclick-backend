package com.victordev.ferreclickbackend.persistence.repository;

import com.victordev.ferreclickbackend.persistence.entity.Cart;
import com.victordev.ferreclickbackend.persistence.entity.CartItem;
import com.victordev.ferreclickbackend.persistence.entity.Product;
import com.victordev.ferreclickbackend.persistence.entity.ProductCategory;
import com.victordev.ferreclickbackend.persistence.entity.Product_ProductCategory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica los cascades ya definidos en las entidades, sin cambiar los mapeos actuales.
 */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RelationshipCascadeTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("Borrar un carrito elimina sus ítems por cascade y orphanRemoval")
    void deletingCartRemovesItsItems() {
        Product product = productRepository.save(product("Producto de carrito"));
        Cart cart = new Cart();
        cart.setCreatedDate(LocalDateTime.of(2024, 4, 1, 10, 0));
        cart.setCompleted(false);
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(2);
        cart.setItems(new ArrayList<>(List.of(item)));
        cartRepository.saveAndFlush(cart);

        entityManager.flush();
        entityManager.clear();
        assertThat(count("select count(i) from CartItem i")).isEqualTo(1L);

        cartRepository.deleteById(cart.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(count("select count(i) from CartItem i")).isZero();
        assertThat(productRepository.findById(product.getId())).isPresent();
    }

    @Test
    @DisplayName("Borrar un producto elimina sus relaciones con categorías y conserva la categoría")
    void deletingProductRemovesItsCategoryLinks() {
        ProductCategory category = productCategoryRepository.save(category("Categoría de producto"));
        Product product = new Product("Producto con categoría", "Descripción", 12.0);
        product.setCategories(new ArrayList<>(List.of(new Product_ProductCategory(product, category))));
        productRepository.saveAndFlush(product);

        entityManager.flush();
        entityManager.clear();
        assertThat(count("select count(pc) from Product_ProductCategory pc")).isEqualTo(1L);

        productRepository.deleteById(product.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(count("select count(pc) from Product_ProductCategory pc")).isZero();
        assertThat(productCategoryRepository.findById(category.getId())).isPresent();
    }

    @Test
    @DisplayName("Borrar una categoría elimina sus relaciones y conserva el producto")
    void deletingCategoryRemovesItsProductLinks() {
        Product product = productRepository.save(product("Producto de categoría"));
        ProductCategory category = new ProductCategory();
        category.setName("Categoría a borrar");
        category.setDescription("Descripción");
        category.setProducts(new ArrayList<>(List.of(new Product_ProductCategory(product, category))));
        productCategoryRepository.saveAndFlush(category);

        entityManager.flush();
        entityManager.clear();
        assertThat(count("select count(pc) from Product_ProductCategory pc")).isEqualTo(1L);

        productCategoryRepository.deleteById(category.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(count("select count(pc) from Product_ProductCategory pc")).isZero();
        assertThat(productRepository.findById(product.getId())).isPresent();
    }

    private Product product(String name) {
        return new Product(name, "Descripción de prueba", 1.0);
    }

    private ProductCategory category(String name) {
        ProductCategory category = new ProductCategory();
        category.setName(name);
        category.setDescription(name);
        return category;
    }

    private long count(String jpql) {
        return entityManager.getEntityManager().createQuery(jpql, Long.class).getSingleResult();
    }
}
