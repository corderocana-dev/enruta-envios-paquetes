package com.enruta.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.enruta.TestDatabaseConfig;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabaseConfig.class)
class CourierControllerTests {

    private static final String PASSWORD = "clave-de-prueba";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM status_history");
        jdbcTemplate.update("DELETE FROM shipments");
        jdbcTemplate.update("DELETE FROM users");
    }

    @Test
    void createsCourierWithoutExposingThePassword() throws Exception {
        postCourier("Ana Prueba", "Ana@Example.com", PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        String storedHash = jdbcTemplate.queryForObject("SELECT password_hash FROM users", String.class);
        assertThat(storedHash).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, storedHash)).isTrue();
    }

    @Test
    void rejectsInvalidData() throws Exception {
        postCourier("", "no-es-un-email", "corta")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").exists())
                .andExpect(jsonPath("$.errors.email").value("El email no es válido"))
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void rejectsRepeatedEmailIgnoringCase() throws Exception {
        createCourier("Ana Prueba", "ana@example.com");

        postCourier("Otra Ana", "ANA@example.com", PASSWORD)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un usuario con ese email"));
    }

    @Test
    void listsOnlyCouriersSortedByName() throws Exception {
        createCourier("Luis Prueba", "luis@example.com");
        createCourier("Ana Prueba", "ana@example.com");
        jdbcTemplate.update("INSERT INTO users (full_name, email, password_hash, role) "
                + "VALUES ('Admin', 'admin@example.com', 'hash-de-prueba', 'ADMIN')");

        mockMvc.perform(get("/api/couriers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].fullName").value("Ana Prueba"))
                .andExpect(jsonPath("$[1].fullName").value("Luis Prueba"));
    }

    @Test
    void assignsAndReassignsShipment() throws Exception {
        long ana = createCourier("Ana Prueba", "ana@example.com");
        long luis = createCourier("Luis Prueba", "luis@example.com");
        long shipment = createShipment();

        assign(shipment, ana).andExpect(status().isOk())
                .andExpect(jsonPath("$.courier.fullName").value("Ana Prueba"));
        mockMvc.perform(get("/api/couriers/" + ana + "/shipments"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(shipment));

        assign(shipment, luis).andExpect(status().isOk());
        mockMvc.perform(get("/api/couriers/" + ana + "/shipments"))
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void doesNotAssignToInactiveOrUnknownCourierNorDeliveredShipment() throws Exception {
        long inactive = createCourier("Ana Prueba", "ana@example.com");
        long active = createCourier("Luis Prueba", "luis@example.com");
        long shipment = createShipment();
        updateCourier(inactive, false).andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));

        assign(shipment, inactive).andExpect(status().isConflict());
        assign(shipment, 999999).andExpect(status().isNotFound());

        jdbcTemplate.update("UPDATE shipments SET status = 'ENTREGADO' WHERE id = ?", shipment);
        assign(shipment, active).andExpect(status().isConflict());
    }

    @Test
    void deactivatesCourierOnlyWithoutPendingShipments() throws Exception {
        long courier = createCourier("Ana Prueba", "ana@example.com");
        long shipment = createShipment();
        assign(shipment, courier).andExpect(status().isOk());

        updateCourier(courier, false).andExpect(status().isConflict());

        jdbcTemplate.update("UPDATE shipments SET status = 'ENTREGADO' WHERE id = ?", shipment);
        updateCourier(courier, false).andExpect(status().isOk());
        mockMvc.perform(get("/api/couriers/" + courier)).andExpect(jsonPath("$.active").value(false));
    }

    private ResultActions postCourier(String fullName, String email, String password) throws Exception {
        return mockMvc.perform(post("/api/couriers").contentType(MediaType.APPLICATION_JSON).content("""
                {"fullName": "%s", "email": "%s", "password": "%s"}
                """.formatted(fullName, email, password)));
    }

    private long createCourier(String fullName, String email) throws Exception {
        return readId(postCourier(fullName, email, PASSWORD));
    }

    private ResultActions updateCourier(long id, boolean active) throws Exception {
        return mockMvc.perform(put("/api/couriers/" + id).contentType(MediaType.APPLICATION_JSON).content("""
                {"fullName": "Ana Prueba", "email": "ana@example.com", "active": %s}
                """.formatted(active)));
    }

    private ResultActions assign(long shipmentId, long courierId) throws Exception {
        return mockMvc.perform(put("/api/shipments/" + shipmentId + "/courier")
                .contentType(MediaType.APPLICATION_JSON).content("{\"courierId\": " + courierId + "}"));
    }

    private long createShipment() throws Exception {
        return readId(mockMvc.perform(post("/api/shipments").contentType(MediaType.APPLICATION_JSON).content("""
                {"senderName": "Tienda de prueba", "recipientName": "Cliente de prueba",
                 "deliveryAddress": "Calle Ejemplo, 1", "postalCode": "41001", "city": "Sevilla",
                 "weightKg": 2.5, "serviceType": "ESTANDAR"}
                """)));
    }

    private long readId(ResultActions result) throws Exception {
        String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(body, "$.id").longValue();
    }
}
