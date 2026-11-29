package com.victordev.ferreclickbackend.web.controller;

import com.victordev.ferreclickbackend.DTOs.api.product.ProductBody;
import com.victordev.ferreclickbackend.DTOs.api.product.ProductResponse;
import com.victordev.ferreclickbackend.security.WebSecurity;
import com.victordev.ferreclickbackend.service.IProductService;
import com.victordev.ferreclickbackend.web.filter.JwtAuthenticationFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Caracteriza los contratos HTTP vigentes de ProductController: paginación por page/size,
 * cuerpo de respuesta, multipart/form-data en creación y 204 en borrado.
 */
@WebMvcTest(controllers = ProductController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {WebSecurity.class, JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(authorities = {"product:create", "product:update", "product:delete"})
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IProductService productService;

    private static final String PRODUCT_JSON =
            "{\"id\":7,\"name\":\"Martillo\",\"description\":\"Descripción\","
                    + "\"image\":\"https://example.com/martillo.png\",\"price\":10.5,\"categoryIds\":[3]}";

    private static final String UNSORTED_JSON = "{\"empty\":true,\"sorted\":false,\"unsorted\":true}";

    @Test
    @DisplayName("GET /api/products usa page y size y devuelve una página con productos")
    void getAllProductsUsesPageAndSizeParameters() throws Exception {
        when(productService.getAllProducts(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(productResponse())));

        mockMvc.perform(get("/api/products").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(7))
                .andExpect(jsonPath("$.content[0].name").value("Martillo"));

        ArgumentCaptor<PageRequest> pageRequest = ArgumentCaptor.forClass(PageRequest.class);
        verify(productService).getAllProducts(pageRequest.capture());
        assertThat(pageRequest.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageRequest.getValue().getPageSize()).isEqualTo(5);
    }

    @Test
    @DisplayName("GET /api/products/{id} devuelve 200 con el producto")
    void getProductByIdReturnsOk() throws Exception {
        when(productService.getProductById(7L)).thenReturn(productResponse());

        mockMvc.perform(get("/api/products/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    @DisplayName("POST /api/products acepta multipart/form-data y responde 200 con el producto")
    void createProductAcceptsMultipartRequest() throws Exception {
        when(productService.createProduct(any(ProductBody.class))).thenReturn(productResponse());

        MockMultipartFile image =
                new MockMultipartFile("image", "martillo.png", "image/png", new byte[]{1, 2});

        mockMvc.perform(multipart("/api/products")
                        .file(image)
                        .param("name", "Martillo")
                        .param("description", "Descripción")
                        .param("price", "10.5")
                        .param("categoryIds", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));

        ArgumentCaptor<ProductBody> body = ArgumentCaptor.forClass(ProductBody.class);
        verify(productService).createProduct(body.capture());
        assertThat(body.getValue().getName()).isEqualTo("Martillo");
        assertThat(body.getValue().getImage()).isNotNull();
        assertThat(body.getValue().getCategoryIds()).containsExactly(3L);
    }

    @Test
    @DisplayName("DELETE /api/products/{id} responde 204 sin cuerpo")
    void deleteProductReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/products/7"))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct(7L);
    }

    @Test
    @DisplayName("GET /api/products congela byte a byte el JSON paginado del contrato v1")
    void getAllProductsFreezesFullJson() throws Exception {
        when(productService.getAllProducts(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(productResponse()), PageRequest.of(1, 5), 7));

        String body = mockMvc.perform(get("/api/products").param("page", "1").param("size", "5"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(body).isEqualTo("{\"content\":[" + PRODUCT_JSON + "],"
                + "\"pageable\":{\"pageNumber\":1,\"pageSize\":5,\"sort\":" + UNSORTED_JSON
                + ",\"offset\":5,\"paged\":true,\"unpaged\":false},"
                + "\"last\":true,\"totalElements\":6,\"totalPages\":2,\"size\":5,\"number\":1,"
                + "\"sort\":" + UNSORTED_JSON + ",\"first\":false,\"numberOfElements\":1,\"empty\":false}");
    }

    @Test
    @DisplayName("GET /api/products/category/{id} congela byte a byte el JSON paginado del contrato v1")
    void getProductsByCategoryFreezesFullJson() throws Exception {
        when(productService.getProductsByCategory(any(Long.class), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(productResponse()), PageRequest.of(0, 2), 3));

        String body = mockMvc.perform(get("/api/products/category/3").param("page", "0").param("size", "2"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(body).isEqualTo("{\"content\":[" + PRODUCT_JSON + "],"
                + "\"pageable\":{\"pageNumber\":0,\"pageSize\":2,\"sort\":" + UNSORTED_JSON
                + ",\"offset\":0,\"paged\":true,\"unpaged\":false},"
                + "\"last\":false,\"totalElements\":3,\"totalPages\":2,\"size\":2,\"number\":0,"
                + "\"sort\":" + UNSORTED_JSON + ",\"first\":true,\"numberOfElements\":1,\"empty\":false}");
    }

    @Test
    @DisplayName("GET /api/products conserva el pageable \"INSTANCE\" de una página no paginada")
    void getAllProductsFreezesUnpagedJson() throws Exception {
        when(productService.getAllProducts(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(productResponse())));

        String body = mockMvc.perform(get("/api/products"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(body).isEqualTo("{\"content\":[" + PRODUCT_JSON + "],"
                + "\"pageable\":\"INSTANCE\",\"last\":true,\"totalElements\":1,\"totalPages\":1,"
                + "\"size\":1,\"number\":0,\"sort\":" + UNSORTED_JSON
                + ",\"first\":true,\"numberOfElements\":1,\"empty\":false}");
    }

    private ProductResponse productResponse() {
        ProductResponse response = new ProductResponse();
        response.setId(7L);
        response.setName("Martillo");
        response.setDescription("Descripción");
        response.setImage("https://example.com/martillo.png");
        response.setPrice(10.5);
        response.setCategoryIds(List.of(3L));
        return response;
    }
}
