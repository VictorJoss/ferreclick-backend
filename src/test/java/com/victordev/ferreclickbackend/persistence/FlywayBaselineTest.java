package com.victordev.ferreclickbackend.persistence;

import com.victordev.ferreclickbackend.service.ICloudinaryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class FlywayBaselineTest {

    private static final List<String> BASELINE_TABLES = List.of(
            "CART",
            "CART_ITEM",
            "IMAGE",
            "PERMISSION",
            "PRODUCT",
            "PRODUCT_CATEGORY",
            "PRODUCT_PRODUCT_CATEGORY",
            "ROLE",
            "ROLE_PERMISSION",
            "USER"
    );

    @MockBean
    private ICloudinaryService cloudinaryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void appliesBaselineMigrationAndCreatesEveryEntityTable() {
        Integer successfulMigrations = jdbcTemplate.queryForObject(
                "select count(*) from \"flyway_schema_history\" where \"version\" = '1' and \"success\" = true",
                Integer.class
        );
        assertEquals(1, successfulMigrations);

        String placeholders = String.join(", ", Collections.nCopies(BASELINE_TABLES.size(), "?"));
        Integer createdTables = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.tables " +
                        "where table_schema = 'PUBLIC' and table_name in (" + placeholders + ")",
                Integer.class,
                BASELINE_TABLES.toArray()
        );
        assertEquals(BASELINE_TABLES.size(), createdTables);
    }
}
