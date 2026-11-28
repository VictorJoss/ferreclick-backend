package com.victordev.ferreclickbackend.persistence;

import com.victordev.ferreclickbackend.DTOs.api.user.RegistrationBody;
import com.victordev.ferreclickbackend.exceptions.role.TheRoleNotFoundException;
import com.victordev.ferreclickbackend.exceptions.user.UserRegistrationException;
import com.victordev.ferreclickbackend.persistence.entity.Role;
import com.victordev.ferreclickbackend.persistence.entity.User;
import com.victordev.ferreclickbackend.persistence.repository.UserRepository;
import com.victordev.ferreclickbackend.service.ICloudinaryService;
import com.victordev.ferreclickbackend.service.IUserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifica el seed esencial de roles y permisos y su efecto en el registro de usuarios.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SeedEssentialDataTest {

    private static final List<String> CUSTOMER_PERMISSIONS = List.of(
            "user:read", "cart:add-product", "cart:read", "cart:remove-product", "cart:pay"
    );

    private static final List<String> ADMIN_PERMISSIONS = List.of(
            "user:read", "cart:add-product", "cart:read", "cart:remove-product", "cart:pay",
            "product:create", "product:update", "product:delete",
            "category:create", "category:update", "category:delete", "analytics:read"
    );

    @MockBean
    private ICloudinaryService cloudinaryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private IUserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("V2 aplica una sola vez y siembra la matriz de permisos aprobada")
    void seedsRolesPermissionsAndAssignmentsExactlyOnce() {
        assertEquals(1, count("select count(*) from \"flyway_schema_history\" " +
                "where \"version\" = '2' and \"success\" = true"));
        assertEquals(1, count("select count(*) from \"flyway_schema_history\" " +
                "where \"version\" = '3' and \"success\" = true"));
        assertEquals(2, count("select count(*) from role"));
        assertEquals(12, count("select count(*) from permission"));
        assertEquals(17, count("select count(*) from role_permission"));

        assertThat(permissionsOf("CUSTOMER")).containsExactlyInAnyOrderElementsOf(CUSTOMER_PERMISSIONS);
        assertThat(permissionsOf("ADMIN")).containsExactlyInAnyOrderElementsOf(ADMIN_PERMISSIONS);
        assertThat(permissionsOf("CUSTOMER")).hasSize(5);
        assertThat(permissionsOf("ADMIN")).hasSize(12);
    }

    @Test
    @DisplayName("Reejecutar V2 y V3 sobre datos existentes no duplica filas")
    void seedIsIdempotentOnExistingData() throws Exception {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(
                new ClassPathResource("db/migration/V2__seed_essential_data.sql"),
                new ClassPathResource("db/migration/V3__seed_analytics_read_permission.sql"));
        populator.execute(jdbcTemplate.getDataSource());

        assertEquals(2, count("select count(*) from role"));
        assertEquals(12, count("select count(*) from permission"));
        assertEquals(17, count("select count(*) from role_permission"));
    }

    @Test
    @DisplayName("V3 asigna analytics:read solo al rol ADMIN")
    void analyticsReadIsAssignedOnlyToAdmin() {
        assertThat(permissionsOf("ADMIN")).contains("analytics:read");
        assertThat(permissionsOf("CUSTOMER")).doesNotContain("analytics:read");
    }

    @Test
    @DisplayName("El seed no crea usuarios, por lo que no existe ningún ADMIN")
    void seedDoesNotCreateUsers() {
        assertEquals(0, count("select count(*) from user u " +
                "join role r on r.id = u.role_id where r.name = 'ADMIN'"));
    }

    @Test
    @DisplayName("Un CUSTOMER se registra con los permisos sembrados y su carrito inicial")
    void registersCustomerWithSeededAuthorities() {
        userService.registerUser(registration("CUSTOMER", "seed-customer", "seed-customer@example.com"));

        User saved = userRepository.findByUsernameIgnoreCase("seed-customer").orElseThrow();
        assertThat(saved.getRole().getName()).isEqualTo(Role.RoleEnum.CUSTOMER);
        assertThat(saved.getCarts()).hasSize(1);
        List<String> expectedAuthorities = new ArrayList<>(CUSTOMER_PERMISSIONS);
        expectedAuthorities.add("ROLE_CUSTOMER");
        assertThat(saved.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .containsExactlyInAnyOrderElementsOf(expectedAuthorities);
    }

    @Test
    @DisplayName("El rol ADMIN sembrado sigue sin poder autoasignarse en el registro público")
    void keepsAdminRegistrationBlockWithSeededRolePresent() {
        assertThatThrownBy(() -> userService.registerUser(
                registration("ADMIN", "seed-admin", "seed-admin@example.com")))
                .isInstanceOf(UserRegistrationException.class)
                .hasCauseInstanceOf(TheRoleNotFoundException.class)
                .hasRootCauseMessage("Role 'ADMIN' is not allowed to be retrieved");

        assertThat(userRepository.findByUsernameIgnoreCase("seed-admin")).isEmpty();
    }

    private RegistrationBody registration(String role, String username, String email) {
        RegistrationBody body = new RegistrationBody();
        body.setName("Sembrado");
        body.setUsername(username);
        body.setEmail(email);
        body.setPassword("Password1");
        body.setRole(role);
        return body;
    }

    private List<String> permissionsOf(String roleName) {
        return jdbcTemplate.queryForList(
                "select p.name from role_permission rp " +
                        "join role r on r.id = rp.role_id " +
                        "join permission p on p.id = rp.permission_id " +
                        "where r.name = ?",
                String.class,
                roleName
        );
    }

    private int count(String sql) {
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
}
