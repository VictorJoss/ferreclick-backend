package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.DTOs.api.cart.AddToCartRequest;
import com.victordev.ferreclickbackend.DTOs.api.v2.AddedToCartResponseV2;
import com.victordev.ferreclickbackend.DTOs.api.v2.ApiResponse;
import com.victordev.ferreclickbackend.DTOs.api.v2.CartResponseV2;
import com.victordev.ferreclickbackend.service.ICartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Carrito del contrato V2: envelope {@code data} y productos con {@code id}.
 */
@RestController
@RequestMapping("/api/v2/cart")
@RequiredArgsConstructor
@Tag(name = "V2 - Carrito", description = "Contrato V2: envelope data y productos con id")
public class CartControllerV2 {

    private final ICartService cartService;

    /**
     * Añade un producto al carrito. Se considera una alta: 201 con cuerpo y Location al carrito.
     *
     * @param addToCartRequest producto, cantidad y usuario.
     * @return respuesta 201 con el producto añadido.
     */
    @PreAuthorize("hasAuthority('cart:add-product')")
    @PostMapping("/add-product")
    public ResponseEntity<ApiResponse<AddedToCartResponseV2>> addProduct(
            @RequestBody @Valid AddToCartRequest addToCartRequest) {
        AddedToCartResponseV2 payload = AddedToCartResponseV2.from(
                cartService.addProductToCart(addToCartRequest));
        return ResponseEntity.created(URI.create("/api/v2/cart/" + addToCartRequest.getUserId()))
                .body(new ApiResponse<>(payload));
    }

    /**
     * Obtiene el carrito activo de un usuario.
     *
     * @param userId identificador del usuario.
     * @return respuesta 200 con el carrito.
     */
    @PreAuthorize("hasAuthority('cart:read')")
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<CartResponseV2>> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(new ApiResponse<>(CartResponseV2.from(cartService.getCartByUserId(userId))));
    }

    /**
     * Quita un producto del carrito.
     *
     * @param userId    identificador del usuario.
     * @param productId identificador del producto.
     * @return respuesta 204 sin cuerpo.
     */
    @PreAuthorize("hasAuthority('cart:remove-product')")
    @DeleteMapping("/remove-product/{userId}/{productId}")
    public ResponseEntity<Void> removeProduct(@PathVariable Long userId, @PathVariable Long productId) {
        cartService.removeProductFromCart(userId, productId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Vacía el carrito.
     *
     * @param userId identificador del usuario.
     * @return respuesta 204 sin cuerpo.
     */
    @PreAuthorize("hasAuthority('cart:remove-product')")
    @DeleteMapping("/remove-product/all/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Cierra el carrito con el pago simulado heredado (A-13).
     *
     * @param userId identificador del usuario.
     * @return respuesta 204 sin cuerpo.
     */
    @PreAuthorize("hasAuthority('cart:pay')")
    @PostMapping("/pay/{userId}")
    public ResponseEntity<Void> pay(@PathVariable Long userId) {
        cartService.processPaymentCart(userId);
        return ResponseEntity.noContent().build();
    }
}
