package com.victordev.ferreclickbackend.persistence.repository;

import com.victordev.ferreclickbackend.persistence.entity.Cart;
import com.victordev.ferreclickbackend.persistence.entity.CartItem;
import com.victordev.ferreclickbackend.persistence.entity.Product;
import com.victordev.ferreclickbackend.persistence.entity.ProductCategory;
import com.victordev.ferreclickbackend.persistence.entity.Product_ProductCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Congela el resultado de las consultas JPQL de analítica con un dataset conocido.
 * Las tres métricas usan solo carritos completados según A-11.
 */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AnalyticsRepositoryTest {

    @Autowired
    private AnalyticsRepository analyticsRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Product hammer;
    private Product screwdriver;

    @BeforeEach
    void setUp() {
        ProductCategory tools = productCategoryRepository.save(category("Herramientas"));
        ProductCategory manuals = productCategoryRepository.save(category("Manuales"));

        hammer = new Product("Martillo", "Martillo de prueba", 10.0);
        hammer.setCategories(List.of(new Product_ProductCategory(hammer, tools)));
        hammer = productRepository.save(hammer);

        screwdriver = new Product("Destornillador", "Destornillador de prueba", 5.0);
        screwdriver.setCategories(List.of(
                new Product_ProductCategory(screwdriver, tools),
                new Product_ProductCategory(screwdriver, manuals)
        ));
        screwdriver = productRepository.save(screwdriver);

        Cart completedJanuary2024 = cartRepository.save(cart(LocalDateTime.of(2024, 1, 15, 10, 0), true));
        Cart completedFebruary2024 = cartRepository.save(cart(LocalDateTime.of(2024, 2, 20, 11, 0), true));
        Cart completedJanuary2025 = cartRepository.save(cart(LocalDateTime.of(2025, 1, 10, 12, 0), true));
        Cart activeMarch2024 = cartRepository.save(cart(LocalDateTime.of(2024, 3, 5, 13, 0), false));
        Cart activeMarch2025 = cartRepository.save(cart(LocalDateTime.of(2025, 3, 6, 14, 0), false));

        persistItem(completedJanuary2024, hammer, 2);
        persistItem(completedFebruary2024, screwdriver, 3);
        persistItem(completedJanuary2025, hammer, 1);
        persistItem(activeMarch2024, screwdriver, 4);
        persistItem(activeMarch2025, hammer, 5);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("Los ingresos usan solo carritos completados y agrupan por año y mes")
    void monthlyRevenueUsesCompletedCartsAndGroupsByYearAndMonth() {
        List<Object[]> rows = analyticsRepository.findMonthlyRevenue();

        assertThat(rows)
                .extracting(row -> ((Number) row[0]).intValue(), row -> ((Number) row[1]).intValue(),
                        row -> ((Number) row[2]).doubleValue())
                .containsExactlyInAnyOrder(
                        tuple(2024, 1, 20.0), tuple(2024, 2, 15.0), tuple(2025, 1, 10.0));
    }

    @Test
    @DisplayName("Los productos más añadidos suman unidades de carritos completados")
    void topProductsUseCompletedCartsAndSumQuantities() {
        List<Object[]> rows = analyticsRepository.findMostAddedProductsToCart();

        assertThat(rows)
                .extracting(row -> (String) row[0], row -> ((Number) row[1]).longValue())
                .containsExactlyInAnyOrder(tuple("Martillo", 3L), tuple("Destornillador", 3L));
    }

    @Test
    @DisplayName("La distribución por categorías suma unidades de carritos completados")
    void categoryDistributionUsesCompletedCartsAndSumQuantities() {
        List<Object[]> rows = analyticsRepository.findMostAddedCategoriesToCart();

        assertThat(rows)
                .extracting(row -> (String) row[0], row -> ((Number) row[1]).longValue())
                .containsExactlyInAnyOrder(tuple("Herramientas", 6L), tuple("Manuales", 3L));
    }

    private ProductCategory category(String name) {
        ProductCategory category = new ProductCategory();
        category.setName(name);
        category.setDescription(name);
        return category;
    }

    private Cart cart(LocalDateTime createdDate, boolean completed) {
        Cart cart = new Cart();
        cart.setCreatedDate(createdDate);
        cart.setCompleted(completed);
        return cart;
    }

    private void persistItem(Cart cart, Product product, int quantity) {
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);
        entityManager.persist(item);
    }
}
