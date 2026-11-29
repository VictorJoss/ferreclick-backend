package com.victordev.ferreclickbackend.service.impl;

import com.victordev.ferreclickbackend.DTOs.api.cart.AddToCartRequest;
import com.victordev.ferreclickbackend.DTOs.api.cart.AddedToCartResponse;
import com.victordev.ferreclickbackend.exceptions.cart.ActiveCartConflictException;
import com.victordev.ferreclickbackend.exceptions.cart.CartNotFoundException;
import com.victordev.ferreclickbackend.exceptions.cart.PaymentProcessingException;
import com.victordev.ferreclickbackend.exceptions.product.ProductNotFoundException;
import com.victordev.ferreclickbackend.exceptions.security.IllegalUserException;
import com.victordev.ferreclickbackend.persistence.entity.Cart;
import com.victordev.ferreclickbackend.persistence.entity.CartItem;
import com.victordev.ferreclickbackend.persistence.entity.Product;
import com.victordev.ferreclickbackend.persistence.entity.User;
import com.victordev.ferreclickbackend.persistence.repository.CartRepository;
import com.victordev.ferreclickbackend.service.IAuthService;
import com.victordev.ferreclickbackend.service.IEntityFinderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Caracteriza el comportamiento heredado del carrito. Estos tests no validan un diseño deseable:
 * documentan lo que el sistema hace hoy, incluida la sobrescritura deliberada de cantidad
 * introducida en el commit {@code 2e187bc}.
 */
@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private IEntityFinderService entityFinderService;

    @Mock
    private IAuthService authService;

    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartServiceImpl(cartRepository, entityFinderService, authService);
    }

    @Test
    @DisplayName("Añadir un producto ya presente sobrescribe la cantidad, no la acumula")
    void addProductToCartOverwritesQuantityWhenItemAlreadyExists() {
        User user = userWithActiveCart();
        Cart cart = user.getCarts().get(0);
        Product product = product(100L);
        CartItem existingItem = cartItem(cart, product, 2);
        cart.getItems().add(existingItem);

        when(entityFinderService.getUserById(1L)).thenReturn(user);
        when(authService.isDifferentUser(1L)).thenReturn(false);
        when(entityFinderService.getProductById(100L)).thenReturn(product);

        AddedToCartResponse response = cartService.addProductToCart(addToCartRequest(1L, 100L, 5));

        assertThat(cart.getItems()).hasSize(1);
        assertThat(existingItem.getQuantity()).isEqualTo(5);
        assertThat(response.getProduct()).isSameAs(product);
        assertThat(response.getQuantity()).isEqualTo(5);
        verify(cartRepository, never()).save(any());
    }

    @Test
    @DisplayName("Añadir un producto ausente crea un ítem con la cantidad solicitada")
    void addProductToCartCreatesNewItemWithRequestedQuantity() {
        User user = userWithActiveCart();
        Cart cart = user.getCarts().get(0);
        Product product = product(100L);

        when(entityFinderService.getUserById(1L)).thenReturn(user);
        when(authService.isDifferentUser(1L)).thenReturn(false);
        when(entityFinderService.getProductById(100L)).thenReturn(product);

        AddedToCartResponse response = cartService.addProductToCart(addToCartRequest(1L, 100L, 3));

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).getProduct()).isSameAs(product);
        assertThat(cart.getItems().get(0).getCart()).isSameAs(cart);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(3);
        assertThat(response.getQuantity()).isEqualTo(3);
    }

    @Test
    @DisplayName("El pago simulado marca el carrito activo como completado y crea otro vacío")
    void processPaymentCartCompletesActiveCartAndOpensANewOne() {
        User user = userWithActiveCart();
        Cart activeCart = user.getCarts().get(0);
        activeCart.getItems().add(cartItem(activeCart, product(100L), 2));

        when(entityFinderService.getUserById(1L)).thenReturn(user);
        when(authService.isDifferentUser(1L)).thenReturn(false);
        when(cartRepository.saveAndFlush(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        cartService.processPaymentCart(1L);

        assertThat(activeCart.isCompleted()).isTrue();
        assertThat(user.getCarts()).hasSize(2);
        Cart newCart = user.getCarts().get(1);
        assertThat(newCart.isCompleted()).isFalse();
        assertThat(newCart.getItems()).isEmpty();
        assertThat(newCart.getCreatedDate()).isNotNull();
        assertThat(newCart.getUser()).isSameAs(user);

        ArgumentCaptor<Cart> savedCart = ArgumentCaptor.forClass(Cart.class);
        verify(cartRepository).save(savedCart.capture());
        assertThat(savedCart.getValue()).isSameAs(newCart);
        InOrder order = inOrder(cartRepository);
        order.verify(cartRepository).saveAndFlush(activeCart);
        order.verify(cartRepository).save(any(Cart.class));
        verify(entityFinderService, times(2)).getUserById(1L);
        verify(authService).isDifferentUser(1L);
    }

    @Test
    @DisplayName("Un segundo carrito activo se traduce a ActiveCartConflictException")
    void createCartTranslatesUniqueConstraintViolationIntoConflict() {
        User user = userWithActiveCart();
        when(entityFinderService.getUserById(1L)).thenReturn(user);
        when(cartRepository.save(any(Cart.class)))
                .thenThrow(new DataIntegrityViolationException("UQ_cart_active_user"));

        assertThatThrownBy(() -> cartService.createCart(user))
                .isInstanceOf(ActiveCartConflictException.class)
                .hasMessage("User already has an active cart.");
    }

    @Test
    @DisplayName("El conflicto de carrito activo durante el pago no se disfraza de error de pago")
    void processPaymentCartPropagatesActiveCartConflict() {
        User user = userWithActiveCart();
        user.getCarts().get(0).getItems().add(cartItem(user.getCarts().get(0), product(100L), 1));

        when(entityFinderService.getUserById(1L)).thenReturn(user);
        when(authService.isDifferentUser(1L)).thenReturn(false);
        when(cartRepository.save(any(Cart.class)))
                .thenThrow(new DataIntegrityViolationException("UQ_cart_active_user"));

        assertThatThrownBy(() -> cartService.processPaymentCart(1L))
                .isInstanceOf(ActiveCartConflictException.class)
                .isNotInstanceOf(PaymentProcessingException.class);
        verify(cartRepository).saveAndFlush(user.getCarts().get(0));
    }

    @Test
    @DisplayName("El pago rechaza un carrito vacío sin crear otro carrito")
    void processPaymentCartRejectsEmptyCart() {
        User user = userWithActiveCart();

        when(entityFinderService.getUserById(1L)).thenReturn(user);
        when(authService.isDifferentUser(1L)).thenReturn(false);

        assertThatThrownBy(() -> cartService.processPaymentCart(1L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Cannot process payment. Cart is empty.");

        verify(cartRepository, never()).save(any());
    }

    @Test
    @DisplayName("isDifferentUser devuelve true para otro usuario y bloquea la operación")
    void cartOperationsRejectADifferentUser() {
        User user = userWithActiveCart();
        when(entityFinderService.getUserById(1L)).thenReturn(user);
        when(authService.isDifferentUser(1L)).thenReturn(true);

        assertThatThrownBy(() -> cartService.getCartByUserId(1L))
                .isInstanceOf(IllegalUserException.class)
                .hasMessage("User is not authorized to remove products from this cart.");

        verify(entityFinderService, never()).getProductById(any());
    }

    @Test
    @DisplayName("Sin carrito activo se informa CartNotFoundException")
    void getCartByUserIdFailsWhenThereIsNoActiveCart() {
        User user = userWithActiveCart();
        user.setCarts(new ArrayList<>());

        when(entityFinderService.getUserById(1L)).thenReturn(user);
        when(authService.isDifferentUser(1L)).thenReturn(false);

        assertThatThrownBy(() -> cartService.getCartByUserId(1L))
                .isInstanceOf(CartNotFoundException.class)
                .hasMessage("No active cart found for the user.");
    }

    private User userWithActiveCart() {
        User user = new User();
        user.setId(1L);
        Cart cart = new Cart();
        cart.setId(10L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());
        cart.setCreatedDate(LocalDateTime.now());
        cart.setCompleted(false);
        user.setCarts(new ArrayList<>(List.of(cart)));
        return user;
    }

    private Product product(Long id) {
        Product product = new Product("Martillo", "Descripción", 10.0);
        product.setId(id);
        return product;
    }

    private CartItem cartItem(Cart cart, Product product, int quantity) {
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);
        return item;
    }

    private AddToCartRequest addToCartRequest(Long userId, Long productId, int quantity) {
        AddToCartRequest request = new AddToCartRequest();
        request.setUserId(userId);
        request.setProductId(productId);
        request.setQuantity(quantity);
        return request;
    }
}
