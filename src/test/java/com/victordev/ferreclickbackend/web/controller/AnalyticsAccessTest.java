package com.victordev.ferreclickbackend.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.victordev.ferreclickbackend.DTOs.api.user.RegistrationBody;
import com.victordev.ferreclickbackend.persistence.entity.Cart;
import com.victordev.ferreclickbackend.persistence.entity.CartItem;
import com.victordev.ferreclickbackend.persistence.entity.Product;
import com.victordev.ferreclickbackend.persistence.entity.ProductCategory;
import com.victordev.ferreclickbackend.persistence.entity.Product_ProductCategory;
import com.victordev.ferreclickbackend.persistence.entity.Role;
import com.victordev.ferreclickbackend.persistence.entity.User;
import com.victordev.ferreclickbackend.persistence.repository.CartRepository;
import com.victordev.ferreclickbackend.persistence.repository.ProductCategoryRepository;
import com.victordev.ferreclickbackend.persistence.repository.ProductRepository;
import com.victordev.ferreclickbackend.persistence.repository.RoleRepository;
import com.victordev.ferreclickbackend.persistence.repository.UserRepository;
import com.victordev.ferreclickbackend.service.ICloudinaryService;
import com.victordev.ferreclickbackend.service.IUserService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica la decisión A-10: las tres métricas exigen analytics:read.
 * Un anónimo recibe 401, un CUSTOMER 403 y un ADMIN 200 con los datos sembrados.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AnalyticsAccessTest {

    private static final List<String> ENDPOINTS = List.of(
            "/api/analytics/monthly-revenue",
            "/api/analytics/top-products",
            "/api/analytics/category-distribution"
    );

    @MockBean
    private ICloudinaryService cloudinaryService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IUserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCategoryRepository productCategoryRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        userService.registerUser(registration(
                "CUSTOMER", "analytics-customer", "analytics-customer@example.com"));
        createAdminUser();
        createCompletedCartData();
        entityManager.flush();
        entityManager.clear();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Las peticiones anónimas a analítica devuelven 401")
    void anonymousRequestsAreUnauthorized() throws Exception {
        for (String endpoint : ENDPOINTS) {
            mockMvc.perform(get(endpoint))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    @DisplayName("Un CUSTOMER autenticado recibe 403 en las tres métricas")
    void customerRequestsAreForbidden() throws Exception {
        String jwt = login("analytics-customer@example.com");

        for (String endpoint : ENDPOINTS) {
            mockMvc.perform(get(endpoint).header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    @DisplayName("Un ADMIN autenticado recibe 200 y las claves acordadas en las tres métricas")
    void adminRequestsAreAllowed() throws Exception {
        String jwt = login("analytics-admin@example.com");

        mockMvc.perform(get("/api/analytics/monthly-revenue")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].year").value(2025))
                .andExpect(jsonPath("$[0].month").value(5))
                .andExpect(jsonPath("$[0].revenue").value(20.0));

        mockMvc.perform(get("/api/analytics/top-products")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productName").value("Martillo de analítica"))
                .andExpect(jsonPath("$[0].totalSold").value(2));

        mockMvc.perform(get("/api/analytics/category-distribution")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryName").value("Herramientas"))
                .andExpect(jsonPath("$[0].count").value(2));
    }

    private void createAdminUser() {
        Role adminRole = roleRepository.findByName(Role.RoleEnum.ADMIN).orElseThrow();
        User admin = new User();
        admin.setName("Analítica");
        admin.setUsername("analytics-admin");
        admin.setEmail("analytics-admin@example.com");
        admin.setPassword(passwordEncoder.encode("Password1"));
        admin.setRole(adminRole);
        admin.setEnabled(true);
        admin.setAccountExpired(false);
        admin.setAccountLocked(false);
        admin.setCredentialsExpired(false);
        admin.setCarts(new ArrayList<>());
        userRepository.save(admin);
    }

    private void createCompletedCartData() {
        ProductCategory tools = new ProductCategory();
        tools.setName("Herramientas");
        tools.setDescription("Herramientas");
        tools = productCategoryRepository.save(tools);

        Product product = new Product("Martillo de analítica", "Producto de prueba", 10.0);
        product.setCategories(List.of(new Product_ProductCategory(product, tools)));
        product = productRepository.save(product);

        Cart cart = new Cart();
        cart.setCreatedDate(LocalDateTime.of(2025, 5, 10, 10, 0));
        cart.setCompleted(true);
        cart = cartRepository.save(cart);

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(2);
        entityManager.persist(item);
    }

    private String login(String email) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Password1\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(body).get("jwt").asText();
    }

    private RegistrationBody registration(String role, String username, String email) {
        RegistrationBody body = new RegistrationBody();
        body.setName("Analítica");
        body.setUsername(username);
        body.setEmail(email);
        body.setPassword("Password1");
        body.setRole(role);
        return body;
    }
}
