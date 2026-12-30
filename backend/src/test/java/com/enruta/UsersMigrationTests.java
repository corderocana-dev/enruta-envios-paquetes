package com.enruta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Comprueba las reglas que protege la propia base de datos. */
@SpringBootTest
@Import(TestDatabaseConfig.class)
@Transactional // deshace los cambios al terminar cada test
class UsersMigrationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void savesUserAsActiveByDefault() {
        insertUser("ana@example.com", "REPARTIDOR");

        Boolean active = jdbcTemplate.queryForObject(
                "SELECT active FROM users WHERE email = 'ana@example.com'", Boolean.class);

        assertThat(active).isTrue();
    }

    @Test
    void rejectsUnknownRole() {
        assertThatThrownBy(() -> insertUser("ana@example.com", "OTRO"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_users_role");
    }

    @Test
    void rejectsDuplicatedEmailIgnoringCase() {
        insertUser("ana@example.com", "ADMIN");

        assertThatThrownBy(() -> insertUser("Ana@Example.com", "ADMIN"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uq_users_email");
    }

    private void insertUser(String email, String role) {
        jdbcTemplate.update(
                "INSERT INTO users (full_name, email, password_hash, role) VALUES (?, ?, ?, ?)",
                "Usuario de prueba", email, "hash-de-prueba", role);
    }
}
