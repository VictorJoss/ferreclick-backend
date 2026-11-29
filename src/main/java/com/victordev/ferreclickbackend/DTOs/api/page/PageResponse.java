package com.victordev.ferreclickbackend.DTOs.api.page;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Getter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * Representación estable del JSON de una página en el contrato v1.
 *
 * <p>Sustituye a la serialización directa de {@code PageImpl}, cuya estructura interna no
 * está garantizada por Spring Data. El orden de propiedades se fija explícitamente para
 * reproducir byte a byte el cuerpo que producía el controlador. {@link Pageable} y
 * {@link Sort} se conservan como tipos para mantener también la forma exacta de sus
 * objetos anidados, incluido el valor {@code "INSTANCE"} de las páginas no paginadas.</p>
 *
 * @param <T> tipo de los elementos de la página
 */
@Getter
@JsonPropertyOrder({"content", "pageable", "last", "totalElements", "totalPages",
        "size", "number", "sort", "first", "numberOfElements", "empty"})
public class PageResponse<T> {

    private final List<T> content;
    private final Pageable pageable;
    private final boolean last;
    private final long totalElements;
    private final int totalPages;
    private final int size;
    private final int number;
    private final Sort sort;
    private final boolean first;
    private final int numberOfElements;
    private final boolean empty;

    /**
     * Construye la representación a partir de una página de Spring Data.
     *
     * @param page página devuelta por el servicio
     */
    public PageResponse(Page<T> page) {
        this.content = page.getContent();
        this.pageable = page.getPageable();
        this.last = page.isLast();
        this.totalElements = page.getTotalElements();
        this.totalPages = page.getTotalPages();
        this.size = page.getSize();
        this.number = page.getNumber();
        this.sort = page.getSort();
        this.first = page.isFirst();
        this.numberOfElements = page.getNumberOfElements();
        this.empty = page.isEmpty();
    }
}
