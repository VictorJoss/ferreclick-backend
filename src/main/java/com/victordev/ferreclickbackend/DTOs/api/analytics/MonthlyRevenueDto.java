package com.victordev.ferreclickbackend.DTOs.api.analytics;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Objeto que contiene la información de los ingresos mensuales.
 */
@Getter
@Setter
@AllArgsConstructor
public class MonthlyRevenueDto {

    /**
     * Año al que corresponde el ingreso.
     */
    private Integer year;
    /**
     * Mes al que corresponde el ingreso.
     */
    private Integer month;
    /**
     * Ingreso total del mes.
     */
    private Double revenue;
}
