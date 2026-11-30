package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.DTOs.api.product.ProductBody;
import com.victordev.ferreclickbackend.DTOs.api.product.ProductResponse;
import com.victordev.ferreclickbackend.DTOs.api.product.UpdateProductBody;
import com.victordev.ferreclickbackend.DTOs.api.v2.ApiResponse;
import com.victordev.ferreclickbackend.service.IProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Productos del contrato V2: paginación con {@link PagedModel} y envelope {@code data}.
 */
@RestController
@RequestMapping("/api/v2/products")
@RequiredArgsConstructor
@Tag(name = "V2 - Productos", description = "Contrato V2: envelope data, PagedModel e id")
public class ProductControllerV2 {

    private final IProductService productService;

    /**
     * Lista productos paginados dentro de {@code data} con {@link PagedModel}.
     *
     * @param page número de página.
     * @param size tamaño de página.
     * @return respuesta 200 con la página.
     */
    @PreAuthorize("permitAll()")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedModel<ProductResponse>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProductResponse> products = productService.getAllProducts(PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(new PagedModel<>(products)));
    }

    /**
     * Obtiene un producto por identificador.
     *
     * @param id identificador del producto.
     * @return respuesta 200 con el producto.
     */
    @PreAuthorize("permitAll()")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(productService.getProductById(id)));
    }

    /**
     * Crea un producto con multipart/form-data, igual que en v1.
     *
     * @param productBody datos del producto.
     * @return respuesta 201 con cuerpo y cabecera Location.
     */
    @PreAuthorize("hasAuthority('product:create')")
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @ModelAttribute @Valid ProductBody productBody) {
        ProductResponse saved = productService.createProduct(productBody);
        return ResponseEntity.created(URI.create("/api/v2/products/" + saved.getId()))
                .body(new ApiResponse<>(saved));
    }

    /**
     * Lista los productos de una categoría con {@link PagedModel}.
     *
     * @param categoryId identificador de la categoría.
     * @param page       número de página.
     * @param size       tamaño de página.
     * @return respuesta 200 con la página.
     */
    @PreAuthorize("permitAll()")
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<PagedModel<ProductResponse>>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProductResponse> products =
                productService.getProductsByCategory(categoryId, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(new PagedModel<>(products)));
    }

    /**
     * Actualiza un producto con multipart/form-data, igual que en v1.
     *
     * @param updateProductBody datos a actualizar.
     * @return respuesta 200 con el producto actualizado.
     */
    @PreAuthorize("hasAuthority('product:update')")
    @PutMapping
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @ModelAttribute @Valid UpdateProductBody updateProductBody) {
        return ResponseEntity.ok(new ApiResponse<>(productService.updateProduct(updateProductBody)));
    }

    /**
     * Borra un producto.
     *
     * @param productId identificador del producto.
     * @return respuesta 204 sin cuerpo.
     */
    @PreAuthorize("hasAuthority('product:delete')")
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }
}
