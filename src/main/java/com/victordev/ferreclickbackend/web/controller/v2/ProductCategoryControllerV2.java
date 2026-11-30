package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.DTOs.api.productCategory.ProductCategoryBody;
import com.victordev.ferreclickbackend.DTOs.api.v2.ApiResponse;
import com.victordev.ferreclickbackend.service.IProductCategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Categorías del contrato V2: envelope {@code data} y códigos uniformes.
 */
@RestController
@RequestMapping("/api/v2/product-categories")
@RequiredArgsConstructor
@Tag(name = "V2 - Categorías", description = "Contrato V2: envelope data y códigos uniformes")
public class ProductCategoryControllerV2 {

    private final IProductCategoryService productCategoryService;

    /**
     * Lista todas las categorías.
     *
     * @return respuesta 200 con la lista dentro de {@code data}.
     */
    @PreAuthorize("permitAll()")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductCategoryBody>>> getAll() {
        return ResponseEntity.ok(new ApiResponse<>(productCategoryService.getCategories()));
    }

    /**
     * Obtiene una categoría por identificador.
     *
     * @param id identificador de la categoría.
     * @return respuesta 200 con la categoría.
     */
    @PreAuthorize("permitAll()")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductCategoryBody>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(productCategoryService.getCategoryById(id)));
    }

    /**
     * Crea una categoría.
     *
     * @param productCategoryBody datos de la categoría.
     * @return respuesta 201 con cuerpo y cabecera Location.
     */
    @PreAuthorize("hasAuthority('category:create')")
    @PostMapping
    public ResponseEntity<ApiResponse<ProductCategoryBody>> create(
            @RequestBody @Valid ProductCategoryBody productCategoryBody) {
        ProductCategoryBody created = productCategoryService.createCategory(productCategoryBody);
        return ResponseEntity.created(URI.create("/api/v2/product-categories/" + created.getId()))
                .body(new ApiResponse<>(created));
    }

    /**
     * Actualiza una categoría.
     *
     * @param categoryBody datos a actualizar.
     * @return respuesta 200 con la categoría actualizada.
     */
    @PreAuthorize("hasAuthority('category:update')")
    @PutMapping
    public ResponseEntity<ApiResponse<ProductCategoryBody>> update(
            @RequestBody @Valid ProductCategoryBody categoryBody) {
        return ResponseEntity.ok(new ApiResponse<>(productCategoryService.updateCategory(categoryBody)));
    }

    /**
     * Borra una categoría.
     *
     * @param categoryId identificador de la categoría.
     * @return respuesta 204 sin cuerpo.
     */
    @PreAuthorize("hasAuthority('category:delete')")
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> delete(@PathVariable Long categoryId) {
        productCategoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}
