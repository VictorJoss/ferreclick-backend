package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.DTOs.api.analytics.CategoryDistributionDto;
import com.victordev.ferreclickbackend.DTOs.api.analytics.MonthlyRevenueDto;
import com.victordev.ferreclickbackend.DTOs.api.analytics.TopProductDto;
import com.victordev.ferreclickbackend.DTOs.api.cart.AddToCartRequest;
import com.victordev.ferreclickbackend.DTOs.api.cart.AddedToCartResponse;
import com.victordev.ferreclickbackend.DTOs.api.cart.CartResponse;
import com.victordev.ferreclickbackend.DTOs.api.product.ProductBody;
import com.victordev.ferreclickbackend.DTOs.api.product.ProductResponse;
import com.victordev.ferreclickbackend.DTOs.api.product.UpdateProductBody;
import com.victordev.ferreclickbackend.DTOs.api.productCategory.ProductCategoryBody;
import com.victordev.ferreclickbackend.DTOs.api.user.RegistrationBody;
import com.victordev.ferreclickbackend.DTOs.api.user.UserDto;
import com.victordev.ferreclickbackend.DTOs.security.LoginRequest;
import com.victordev.ferreclickbackend.DTOs.security.LoginResponse;
import com.victordev.ferreclickbackend.persistence.entity.CartItem;
import com.victordev.ferreclickbackend.persistence.entity.Product;
import com.victordev.ferreclickbackend.security.WebSecurity;
import com.victordev.ferreclickbackend.service.IAnalyticsService;
import com.victordev.ferreclickbackend.service.IAuthService;
import com.victordev.ferreclickbackend.service.ICartService;
import com.victordev.ferreclickbackend.service.IProductCategoryService;
import com.victordev.ferreclickbackend.service.IProductService;
import com.victordev.ferreclickbackend.service.IUserService;
import com.victordev.ferreclickbackend.web.filter.JwtAuthenticationFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Congela el contrato HTTP de las 23 rutas de negocio de V2: envelope {@code data},
 * códigos uniformes, cabeceras {@code Location} y paginación con {@code PagedModel}.
 */
@WebMvcTest(controllers = {
        AuthenticationControllerV2.class,
        UserControllerV2.class,
        ProductControllerV2.class,
        ProductCategoryControllerV2.class,
        CartControllerV2.class,
        AnalyticsControllerV2.class
}, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
        classes = {WebSecurity.class, JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(authorities = {
        "product:create", "product:update", "product:delete",
        "category:create", "category:update", "category:delete",
        "cart:add-product", "cart:read", "cart:remove-product", "cart:pay",
        "analytics:read"
})
class ApiV2ContractTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IAuthService authService;
    @MockBean
    private IUserService userService;
    @MockBean
    private IProductService productService;
    @MockBean
    private IProductCategoryService productCategoryService;
    @MockBean
    private ICartService cartService;
    @MockBean
    private IAnalyticsService analyticsService;

    @Test
    @DisplayName("POST /api/v2/auth/login devuelve 200 con el JWT dentro de data")
    void loginReturnsEnvelopedJwt() throws Exception {
        when(authService.loginUser(any(LoginRequest.class))).thenReturn(new LoginResponse("jwt"));

        mockMvc.perform(post("/api/v2/auth/login")
                        .contentType("application/json")
                        .content("{\"email\":\"cliente@example.com\",\"password\":\"secreto1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.jwt").value("jwt"))
                .andExpect(jsonPath("$.status").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/v2/auth/logout devuelve 204 sin cuerpo (A-21)")
    void logoutReturnsNoContent() throws Exception {
        mockMvc.perform(post("/api/v2/auth/logout"))
                .andExpect(status().isNoContent());

        verify(authService).logout();
    }

    @Test
    @DisplayName("POST /api/v2/user/register devuelve 201, cuerpo con id y Location")
    void registerReturnsCreatedBodyAndLocation() throws Exception {
        when(userService.findUserIdByUsername("cliente")).thenReturn(9L);
        when(userService.getUser(9L)).thenReturn(userDto());

        mockMvc.perform(post("/api/v2/user/register")
                        .contentType("application/json")
                        .content("{\"name\":\"Cliente\",\"username\":\"cliente\","
                                + "\"email\":\"cliente@example.com\",\"password\":\"secreto1\","
                                + "\"role\":\"CUSTOMER\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v2/user/9"))
                .andExpect(jsonPath("$.data.id").value(9))
                .andExpect(jsonPath("$.data.username").value("cliente"));

        verify(userService).registerUser(any(RegistrationBody.class));
    }

    @Test
    @DisplayName("GET /api/v2/user/{id} devuelve 200 con id")
    void getUserReturnsEnvelopedUser() throws Exception {
        when(userService.getUser(9L)).thenReturn(userDto());

        mockMvc.perform(get("/api/v2/user/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(9))
                .andExpect(jsonPath("$.data.name").value("Cliente"));
    }

    @Test
    @DisplayName("GET /api/v2/products usa PagedModel dentro de data con page/size")
    void listProductsUsesPagedModel() throws Exception {
        when(productService.getAllProducts(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(productResponse()), PageRequest.of(1, 5), 7));

        mockMvc.perform(get("/api/v2/products").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(7))
                .andExpect(jsonPath("$.data.page.size").value(5))
                .andExpect(jsonPath("$.data.page.number").value(1))
                .andExpect(jsonPath("$.data.page.totalElements").value(6));
    }

    @Test
    @DisplayName("GET /api/v2/products/{id} devuelve 200 con el producto dentro de data")
    void getProductReturnsEnvelopedProduct() throws Exception {
        when(productService.getProductById(7L)).thenReturn(productResponse());

        mockMvc.perform(get("/api/v2/products/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(7))
                .andExpect(jsonPath("$.data.name").value("Martillo"));
    }

    @Test
    @DisplayName("POST /api/v2/products acepta multipart y devuelve 201 con Location")
    void createProductReturnsCreatedBodyAndLocation() throws Exception {
        when(productService.createProduct(any(ProductBody.class))).thenReturn(productResponse());

        MockMultipartFile image =
                new MockMultipartFile("image", "martillo.png", "image/png", new byte[]{1, 2});

        mockMvc.perform(multipart("/api/v2/products")
                        .file(image)
                        .param("name", "Martillo")
                        .param("description", "Descripción")
                        .param("price", "10.5")
                        .param("categoryIds", "3"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v2/products/7"))
                .andExpect(jsonPath("$.data.id").value(7));
    }

    @Test
    @DisplayName("GET /api/v2/products/category/{id} usa PagedModel con page/size")
    void listProductsByCategoryUsesPagedModel() throws Exception {
        when(productService.getProductsByCategory(any(Long.class), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(productResponse()), PageRequest.of(0, 2), 3));

        mockMvc.perform(get("/api/v2/products/category/3").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(7))
                .andExpect(jsonPath("$.data.page.size").value(2));
    }

    @Test
    @DisplayName("PUT /api/v2/products acepta multipart y devuelve 200 con el producto")
    void updateProductReturnsOk() throws Exception {
        when(productService.updateProduct(any(UpdateProductBody.class))).thenReturn(productResponse());

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/v2/products")
                        .param("id", "7")
                        .param("name", "Martillo")
                        .param("description", "Descripción")
                        .param("price", "10.5")
                        .param("categoryIds", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(7));
    }

    @Test
    @DisplayName("DELETE /api/v2/products/{id} devuelve 204 sin cuerpo")
    void deleteProductReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v2/products/7"))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct(7L);
    }

    @Test
    @DisplayName("GET /api/v2/product-categories devuelve 200 con la lista dentro de data")
    void listCategoriesReturnsEnvelopedList() throws Exception {
        when(productCategoryService.getCategories()).thenReturn(List.of(category(3L)));

        mockMvc.perform(get("/api/v2/product-categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(3));
    }

    @Test
    @DisplayName("GET /api/v2/product-categories/{id} devuelve 200 con la categoría")
    void getCategoryReturnsEnvelopedCategory() throws Exception {
        when(productCategoryService.getCategoryById(3L)).thenReturn(category(3L));

        mockMvc.perform(get("/api/v2/product-categories/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(3));
    }

    @Test
    @DisplayName("POST /api/v2/product-categories devuelve 201 con Location")
    void createCategoryReturnsCreatedBodyAndLocation() throws Exception {
        when(productCategoryService.createCategory(any(ProductCategoryBody.class))).thenReturn(category(3L));

        mockMvc.perform(post("/api/v2/product-categories")
                        .contentType("application/json")
                        .content("{\"name\":\"Herramientas\",\"description\":\"Descripción\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v2/product-categories/3"))
                .andExpect(jsonPath("$.data.id").value(3));
    }

    @Test
    @DisplayName("PUT /api/v2/product-categories devuelve 200 con la categoría actualizada")
    void updateCategoryReturnsOk() throws Exception {
        when(productCategoryService.updateCategory(any(ProductCategoryBody.class))).thenReturn(category(3L));

        mockMvc.perform(putJson("/api/v2/product-categories",
                        "{\"id\":3,\"name\":\"Herramientas\",\"description\":\"Descripción\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(3));
    }

    @Test
    @DisplayName("DELETE /api/v2/product-categories/{id} devuelve 204 sin cuerpo")
    void deleteCategoryReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v2/product-categories/3"))
                .andExpect(status().isNoContent());

        verify(productCategoryService).deleteCategory(3L);
    }

    @Test
    @DisplayName("POST /api/v2/cart/add-product devuelve 201, Location y producto con id (A-21)")
    void addProductToCartReturnsCreatedBodyAndLocation() throws Exception {
        when(cartService.addProductToCart(any(AddToCartRequest.class)))
                .thenReturn(AddedToCartResponse.builder().product(productEntity()).quantity(2).build());

        mockMvc.perform(post("/api/v2/cart/add-product")
                        .contentType("application/json")
                        .content("{\"userId\":9,\"productId\":7,\"quantity\":2}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v2/cart/9"))
                .andExpect(jsonPath("$.data.product.id").value(7))
                .andExpect(jsonPath("$.data.product.producId").doesNotExist())
                .andExpect(jsonPath("$.data.product.productId").doesNotExist())
                .andExpect(jsonPath("$.data.quantity").value(2));
    }

    @Test
    @DisplayName("GET /api/v2/cart/{userId} devuelve el carrito con productos con id")
    void getCartReturnsEnvelopedCart() throws Exception {
        CartItem item = new CartItem();
        item.setId(11L);
        item.setProduct(productEntity());
        item.setQuantity(2);
        when(cartService.getCartByUserId(9L)).thenReturn(CartResponse.builder().cartItems(List.of(item)).build());

        mockMvc.perform(get("/api/v2/cart/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cartItems[0].id").value(11))
                .andExpect(jsonPath("$.data.cartItems[0].product.id").value(7))
                .andExpect(jsonPath("$.data.cartItems[0].product.producId").doesNotExist())
                .andExpect(jsonPath("$.data.cartItems[0].product.productId").doesNotExist())
                .andExpect(jsonPath("$.data.cartItems[0].quantity").value(2));
    }

    @Test
    @DisplayName("DELETE /api/v2/cart/remove-product/{userId}/{productId} devuelve 204")
    void removeProductFromCartReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v2/cart/remove-product/9/7"))
                .andExpect(status().isNoContent());

        verify(cartService).removeProductFromCart(9L, 7L);
    }

    @Test
    @DisplayName("DELETE /api/v2/cart/remove-product/all/{userId} devuelve 204")
    void clearCartReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v2/cart/remove-product/all/9"))
                .andExpect(status().isNoContent());

        verify(cartService).clearCart(9L);
    }

    @Test
    @DisplayName("POST /api/v2/cart/pay/{userId} devuelve 204 sin cuerpo (A-21)")
    void payCartReturnsNoContent() throws Exception {
        mockMvc.perform(post("/api/v2/cart/pay/9"))
                .andExpect(status().isNoContent());

        verify(cartService).processPaymentCart(9L);
    }

    @Test
    @DisplayName("GET /api/v2/analytics/monthly-revenue devuelve la lista dentro de data")
    void monthlyRevenueReturnsEnvelopedList() throws Exception {
        when(analyticsService.getMonthlyRevenue()).thenReturn(List.of(new MonthlyRevenueDto(2026, 11, 25.5)));

        mockMvc.perform(get("/api/v2/analytics/monthly-revenue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].year").value(2026))
                .andExpect(jsonPath("$.data[0].month").value(11));
    }

    @Test
    @DisplayName("GET /api/v2/analytics/top-products devuelve la lista dentro de data")
    void topProductsReturnsEnvelopedList() throws Exception {
        when(analyticsService.getMostAddedProductsToCart()).thenReturn(List.of(new TopProductDto("Martillo", 3L)));

        mockMvc.perform(get("/api/v2/analytics/top-products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].productName").value("Martillo"))
                .andExpect(jsonPath("$.data[0].totalSold").value(3));
    }

    @Test
    @DisplayName("GET /api/v2/analytics/category-distribution devuelve la lista dentro de data")
    void categoryDistributionReturnsEnvelopedList() throws Exception {
        when(analyticsService.getMostAddedCategoriesToCart())
                .thenReturn(List.of(new CategoryDistributionDto("Herramientas", 4L)));

        mockMvc.perform(get("/api/v2/analytics/category-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].categoryName").value("Herramientas"))
                .andExpect(jsonPath("$.data[0].count").value(4));
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder putJson(
            String url, String content) {
        return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(url)
                .contentType("application/json")
                .content(content);
    }

    private static ProductResponse productResponse() {
        ProductResponse response = new ProductResponse();
        response.setId(7L);
        response.setName("Martillo");
        response.setDescription("Descripción");
        response.setImage("https://example.com/martillo.png");
        response.setPrice(10.5);
        response.setCategoryIds(List.of(3L));
        return response;
    }

    private static Product productEntity() {
        Product product = new Product();
        product.setId(7L);
        product.setName("Martillo");
        product.setDescription("Descripción");
        product.setImage("https://example.com/martillo.png");
        product.setPrice(10.5);
        return product;
    }

    private static ProductCategoryBody category(Long id) {
        ProductCategoryBody category = new ProductCategoryBody();
        category.setId(id);
        category.setName("Herramientas");
        category.setDescription("Descripción");
        return category;
    }

    private static UserDto userDto() {
        return UserDto.builder()
                .name("Cliente")
                .username("cliente")
                .email("cliente@example.com")
                .role("CUSTOMER")
                .build();
    }
}
