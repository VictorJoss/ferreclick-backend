package com.victordev.ferreclickbackend.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import java.sql.Connection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Ejecuta V4 sobre un esquema V1-V3 previo con datos heredados, sin Spring Boot ni Flyway,
 * para comprobar la limpieza de duplicados y el constraint de carrito activo único.
 */
class ActiveCartConstraintMigrationTest {

    private static final String MIGRATIONS = "db/migration/";

    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws Exception {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:cart_constraint_v4;DB_CLOSE_DELAY=-1;NON_KEYWORDS=USER", "sa", "");
        dataSource.setDriverClassName("org.h2.Driver");
        jdbcTemplate = new JdbcTemplate(dataSource);

        for (String script : List.of("V1__baseline.sql", "V2__seed_essential_data.sql",
                "V3__seed_analytics_read_permission.sql")) {
            execute(script);
        }
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DROP ALL OBJECTS");
    }

    @Test
    @DisplayName("V4 cierra los duplicados conservando el carrito activo más antiguo y sin borrar items")
    void v4CleansDuplicatesWithoutDeletingItems() throws Exception {
        insertUser(1L, "legacy");
        insertCart(1L, false, 1L);
        insertCart(2L, false, 1L);
        insertCart(3L, true, 1L);
        jdbcTemplate.update("INSERT INTO cart_item (cart_id, product_id, quantity) VALUES (1, NULL, 2)");
        jdbcTemplate.update("INSERT INTO cart_item (cart_id, product_id, quantity) VALUES (2, NULL, 3)");

        execute("V4__single_active_cart_per_user.sql");

        assertThat(isCompleted(1L)).isFalse();
        assertThat(isCompleted(2L)).isTrue();
        assertThat(isCompleted(3L)).isTrue();
        assertThat(count("SELECT COUNT(*) FROM cart_item")).isEqualTo(2);
    }

    @Test
    @DisplayName("V4 rechaza un segundo carrito activo del mismo usuario")
    void v4RejectsSecondActiveCartForSameUser() throws Exception {
        insertUser(1L, "single");
        insertCart(1L, false, 1L);

        execute("V4__single_active_cart_per_user.sql");

        assertThatThrownBy(() -> insertCart(2L, false, 1L))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(count("SELECT COUNT(*) FROM cart WHERE completed = FALSE")).isEqualTo(1);
    }

    @Test
    @DisplayName("V4 admite varios carritos completados y un carrito activo por cada usuario")
    void v4AllowsSeveralCompletedCartsAndDifferentUsers() throws Exception {
        insertUser(1L, "first");
        insertUser(2L, "second");
        insertCart(1L, false, 1L);
        insertCart(2L, false, 2L);

        execute("V4__single_active_cart_per_user.sql");

        insertCart(3L, true, 1L);
        insertCart(4L, true, 1L);

        assertThat(count("SELECT COUNT(*) FROM cart")).isEqualTo(4);
        assertThat(count("SELECT COUNT(*) FROM cart WHERE completed = FALSE")).isEqualTo(2);
    }

    private void execute(String script) throws Exception {
        try (Connection connection = jdbcTemplate.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource(MIGRATIONS + script));
        }
    }

    private void insertUser(long id, String name) {
        jdbcTemplate.update("INSERT INTO user (id, account_expired, account_locked, credentials_expired, enabled, "
                        + "email, name, password, username, role_id) "
                        + "VALUES (?, FALSE, FALSE, FALSE, TRUE, ?, ?, ?, ?, "
                        + "(SELECT id FROM role WHERE name = 'CUSTOMER'))",
                id, name + "@example.com", name, "encoded", name);
    }

    private void insertCart(long id, boolean completed, long userId) {
        jdbcTemplate.update("INSERT INTO cart (id, completed, created_date, user_id) "
                        + "VALUES (?, ?, CURRENT_TIMESTAMP, ?)",
                id, completed, userId);
    }

    private boolean isCompleted(long id) {
        return jdbcTemplate.queryForObject("SELECT completed FROM cart WHERE id = ?", Boolean.class, id);
    }

    private int count(String sql) {
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
}
