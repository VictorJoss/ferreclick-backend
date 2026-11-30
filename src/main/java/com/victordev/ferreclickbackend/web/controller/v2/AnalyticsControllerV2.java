package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.DTOs.api.analytics.CategoryDistributionDto;
import com.victordev.ferreclickbackend.DTOs.api.analytics.MonthlyRevenueDto;
import com.victordev.ferreclickbackend.DTOs.api.analytics.TopProductDto;
import com.victordev.ferreclickbackend.DTOs.api.v2.ApiResponse;
import com.victordev.ferreclickbackend.service.IAnalyticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Analítica del contrato V2: las mismas tres lecturas de v1 dentro de {@code data}.
 */
@RestController
@RequestMapping("/api/v2/analytics")
@RequiredArgsConstructor
@Tag(name = "V2 - Analítica", description = "Contrato V2: envelope data y autoridad analytics:read")
public class AnalyticsControllerV2 {

    private final IAnalyticsService analyticsService;

    /**
     * Obtiene los ingresos mensuales.
     *
     * @return respuesta 200 con la lista dentro de {@code data}.
     */
    @PreAuthorize("hasAuthority('analytics:read')")
    @GetMapping("/monthly-revenue")
    public ResponseEntity<ApiResponse<List<MonthlyRevenueDto>>> getMonthlyRevenue() {
        return ResponseEntity.ok(new ApiResponse<>(analyticsService.getMonthlyRevenue()));
    }

    /**
     * Obtiene los productos más añadidos al carrito.
     *
     * @return respuesta 200 con la lista dentro de {@code data}.
     */
    @PreAuthorize("hasAuthority('analytics:read')")
    @GetMapping("/top-products")
    public ResponseEntity<ApiResponse<List<TopProductDto>>> getMostAddedProductsToCart() {
        return ResponseEntity.ok(new ApiResponse<>(analyticsService.getMostAddedProductsToCart()));
    }

    /**
     * Obtiene las categorías más añadidas al carrito.
     *
     * @return respuesta 200 con la lista dentro de {@code data}.
     */
    @PreAuthorize("hasAuthority('analytics:read')")
    @GetMapping("/category-distribution")
    public ResponseEntity<ApiResponse<List<CategoryDistributionDto>>> getMostAddedCategoriesToCart() {
        return ResponseEntity.ok(new ApiResponse<>(analyticsService.getMostAddedCategoriesToCart()));
    }
}
