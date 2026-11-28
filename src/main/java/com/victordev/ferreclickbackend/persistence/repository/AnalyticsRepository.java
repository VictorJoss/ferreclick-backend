package com.victordev.ferreclickbackend.persistence.repository;

import com.victordev.ferreclickbackend.persistence.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de la entidad `CartItem`.
 */
@Repository
public interface AnalyticsRepository extends JpaRepository<CartItem, Long> {

    /**
     * Obtiene el total de ingresos de cada mes y año, usando solo carritos completados.
     * @return Lista de objetos que contienen año, mes y total de ingresos.
     */
    @Query("SELECT YEAR(c.createdDate) AS year, MONTH(c.createdDate) AS month, " +
            "SUM(ci.quantity * p.price) AS revenue " +
            "FROM CartItem ci JOIN ci.product p JOIN ci.cart c " +
            "WHERE c.completed = true " +
            "GROUP BY YEAR(c.createdDate), MONTH(c.createdDate) " +
            "ORDER BY year, month")
    List<Object[]> findMonthlyRevenue();

    /**
     * Obtiene los productos más añadidos en carritos completados.
     * @return Lista de objetos que contienen el nombre del producto y el total de unidades.
     */
    @Query("SELECT p.name, SUM(ci.quantity) AS totalSold " +
            "FROM CartItem ci JOIN ci.product p JOIN ci.cart c " +
            "WHERE c.completed = true " +
            "GROUP BY p.name ORDER BY totalSold DESC")
    List<Object[]> findMostAddedProductsToCart();

    /**
     * Obtiene las categorías con más unidades en carritos completados.
     * @return Lista de objetos que contienen el nombre de la categoría y el total de unidades.
     */
    @Query("""
    SELECT pc.name AS categoryName, SUM(ci.quantity) AS categoryCount
    FROM CartItem ci
    JOIN ci.cart c
    JOIN ci.product p
    JOIN p.categories pc_p
    JOIN pc_p.category pc
    WHERE c.completed = true
    GROUP BY pc.name
    ORDER BY categoryCount DESC
    """)
    List<Object[]> findMostAddedCategoriesToCart();
}
