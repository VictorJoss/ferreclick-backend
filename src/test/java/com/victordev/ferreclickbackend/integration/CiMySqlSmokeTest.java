package com.victordev.ferreclickbackend.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.victordev.ferreclickbackend.persistence.entity.Product;
import com.victordev.ferreclickbackend.persistence.repository.ProductRepository;
import com.victordev.ferreclickbackend.persistence.repository.UserRepository;
import com.victordev.ferreclickbackend.service.ICloudinaryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Capa de integración de T-23: se ejecuta solo contra MySQL 8 efímero en el job dedicado de CI.
 * La etiqueta {@code integration} queda excluida del {@code clean verify} hermético.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("integration")
@Tag("integration")
class CiMySqlSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @MockBean
    private ICloudinaryService cloudinaryService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Flyway aplica V1-V4 y siembra los roles y permisos esenciales en MySQL 8")
    void migrationsAndSeedAreApplied() {
        assertThat(count("select count(*) from flyway_schema_history "
                + "where version in ('1', '2', '3', '4') and success = true")).isEqualTo(4);
        assertThat(count("select count(*) from role")).isEqualTo(2);
        assertThat(count("select count(*) from permission")).isEqualTo(12);
        assertThat(count("select count(*) from role_permission")).isEqualTo(17);

        assertThat(permissionsOf("CUSTOMER")).containsExactlyInAnyOrder(
                "user:read", "cart:add-product", "cart:read", "cart:remove-product", "cart:pay");
        assertThat(permissionsOf("ADMIN")).contains("analytics:read");
    }

    @Test
    @DisplayName("Las rutas representativas de v1 y V2 funcionan con JWT sobre MySQL 8")
    void v1AndV2RoutesWorkWithJwt() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String username = "ci-customer-" + suffix;
        String email = username + "@example.com";

        mockMvc.perform(post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"CI Customer\",\"username\":\"" + username + "\","
                                + "\"email\":\"" + email + "\",\"password\":\"Password1\","
                                + "\"role\":\"CUSTOMER\"}"))
                .andExpect(status().isCreated());

        Long userId = userRepository.findByUsernameIgnoreCase(username).orElseThrow().getId();
        String jwt = login(email);

        mockMvc.perform(get("/api/user/{userId}", userId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));

        mockMvc.perform(get("/api/v2/user/{userId}", userId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(userId))
                .andExpect(jsonPath("$.data.username").value(username));

        Product product = productRepository.save(
                new Product("ci-product-" + suffix, "Producto de integración", 10.5));

        mockMvc.perform(post("/api/cart/add-product")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addToCartRequest(userId, product.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.product.productId").value(product.getId()))
                .andExpect(jsonPath("$.product.producId").doesNotExist());

        mockMvc.perform(post("/api/v2/cart/add-product")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addToCartRequest(userId, product.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v2/cart/" + userId))
                .andExpect(jsonPath("$.data.product.id").value(product.getId()));

        mockMvc.perform(get("/api/v2/cart/{userId}", userId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cartItems[0].product.id").value(product.getId()));

        mockMvc.perform(get("/api/cart/{userId}", userId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartItems[0].product.productId").value(product.getId()))
                .andExpect(jsonPath("$.cartItems[0].product.producId").doesNotExist());

        mockMvc.perform(get("/api/v2/products")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page.size").value(5));
    }

    private String login(String email) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Password1\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        return objectMapper.readTree(body).get("jwt").asText();
    }

    private static String addToCartRequest(Long userId, Long productId) {
        return "{\"userId\":" + userId + ",\"productId\":" + productId + ",\"quantity\":2}";
    }

    private List<String> permissionsOf(String roleName) {
        return jdbcTemplate.queryForList(
                "select p.name from role_permission rp "
                        + "join role r on r.id = rp.role_id "
                        + "join permission p on p.id = rp.permission_id "
                        + "where r.name = ?",
                String.class,
                roleName
        );
    }

    private int count(String sql) {
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
}
