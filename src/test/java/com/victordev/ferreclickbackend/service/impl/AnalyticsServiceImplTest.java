package com.victordev.ferreclickbackend.service.impl;

import com.victordev.ferreclickbackend.DTOs.api.analytics.CategoryDistributionDto;
import com.victordev.ferreclickbackend.DTOs.api.analytics.MonthlyRevenueDto;
import com.victordev.ferreclickbackend.DTOs.api.analytics.TopProductDto;
import com.victordev.ferreclickbackend.exceptions.Analytics.AnalyticsDataNotFoundException;
import com.victordev.ferreclickbackend.persistence.repository.AnalyticsRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

/**
 * Verifica el mapeo de las consultas de analítica y que las listas vacías
 * conservan AnalyticsDataNotFoundException en lugar de envolverla (A-11).
 */
@ExtendWith(MockitoExtension.class)
class AnalyticsServiceImplTest {

    @Mock
    private AnalyticsRepository analyticsRepository;

    @InjectMocks
    private AnalyticsServiceImpl analyticsService;

    @Test
    @DisplayName("Los ingresos conservan año, mes e importe en el DTO")
    void monthlyRevenueMapsYearMonthAndRevenue() {
        when(analyticsRepository.findMonthlyRevenue()).thenReturn(List.of(
                new Object[]{2024, 1, 20.0},
                new Object[]{2025, 1, 10.0}
        ));

        List<MonthlyRevenueDto> result = analyticsService.getMonthlyRevenue();

        assertThat(result)
                .extracting(MonthlyRevenueDto::getYear, MonthlyRevenueDto::getMonth, MonthlyRevenueDto::getRevenue)
                .containsExactly(tuple(2024, 1, 20.0), tuple(2025, 1, 10.0));
    }

    @Test
    @DisplayName("Los productos y las categorías conservan las claves y suman unidades")
    void productAndCategoryMetricsMapQuantities() {
        when(analyticsRepository.findMostAddedProductsToCart())
                .thenReturn(List.<Object[]>of(new Object[]{"Martillo", 3L}));
        when(analyticsRepository.findMostAddedCategoriesToCart())
                .thenReturn(List.<Object[]>of(new Object[]{"Herramientas", 6L}));

        List<TopProductDto> products = analyticsService.getMostAddedProductsToCart();
        List<CategoryDistributionDto> categories = analyticsService.getMostAddedCategoriesToCart();

        assertThat(products)
                .extracting(TopProductDto::getProductName, TopProductDto::getTotalSold)
                .containsExactly(tuple("Martillo", 3L));
        assertThat(categories)
                .extracting(CategoryDistributionDto::getCategoryName, CategoryDistributionDto::getCount)
                .containsExactly(tuple("Herramientas", 6L));
    }

    @Test
    @DisplayName("Una lista vacía se traduce en AnalyticsDataNotFoundException, no en AnalyticsException")
    void emptyResultsKeepDataTypeNotFoundException() {
        when(analyticsRepository.findMonthlyRevenue()).thenReturn(List.<Object[]>of());
        when(analyticsRepository.findMostAddedProductsToCart()).thenReturn(List.<Object[]>of());
        when(analyticsRepository.findMostAddedCategoriesToCart()).thenReturn(List.<Object[]>of());

        assertThatThrownBy(() -> analyticsService.getMonthlyRevenue())
                .isInstanceOf(AnalyticsDataNotFoundException.class);
        assertThatThrownBy(() -> analyticsService.getMostAddedProductsToCart())
                .isInstanceOf(AnalyticsDataNotFoundException.class);
        assertThatThrownBy(() -> analyticsService.getMostAddedCategoriesToCart())
                .isInstanceOf(AnalyticsDataNotFoundException.class);
    }
}
