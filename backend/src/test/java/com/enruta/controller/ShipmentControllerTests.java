package com.enruta.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
import org.springframework.test.web.servlet.MockMvc;

/** Prueba la API completa: petición, validación, servicio y base de datos. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabaseConfig.class)
class ShipmentControllerTests {

    private static final String VALID_SHIPMENT = """
            {
              "senderName": "Tienda de prueba",
              "recipientName": "Cliente de prueba",
              "recipientPhone": "600 000 000",
              "deliveryAddress": "Calle Ejemplo, 1",
              "postalCode": "41001",
              "city": "Sevilla",
              "weightKg": 2.5,
              "serviceType": "URGENTE"
            }
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM status_history");
        jdbcTemplate.update("DELETE FROM shipments");
    }

    @Test
    void createsShipmentWithTrackingCodeAndFirstHistoryEntry() throws Exception {
        String location = mockMvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_SHIPMENT))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.trackingCode", matchesPattern("ENR[2-9A-HJKMNP-Z]{10}")))
                .andExpect(jsonPath("$.status").value("REGISTRADO"))
                .andExpect(jsonPath("$.courier").value(nullValue()))
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recipientName").value("Cliente de prueba"));
        mockMvc.perform(get(location + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("REGISTRADO"));
    }

    @Test
    void reportsEveryInvalidField() throws Exception {
        String invalid = VALID_SHIPMENT.replace("Cliente de prueba", " ").replace("41001", "41").replace("2.5", "0");

        mockMvc.perform(post("/api/shipments").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.recipientName").value("El destinatario es obligatorio"))
                .andExpect(jsonPath("$.errors.postalCode").value("El código postal debe tener 5 cifras"))
                .andExpect(jsonPath("$.errors.weightKg").value("El peso debe ser mayor que 0"));
    }

    @Test
    void explainsAllowedValuesWhenServiceTypeIsUnknown() throws Exception {
        mockMvc.perform(post("/api/shipments").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SHIPMENT.replace("URGENTE", "EXPRES")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("ESTANDAR, URGENTE")));
    }

    @Test
    void filtersByStatusWithPagination() throws Exception {
        createShipment();
        long collected = createShipment();
        setStatus(collected, "RECOGIDO");

        mockMvc.perform(get("/api/shipments").param("status", "RECOGIDO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(collected));
        mockMvc.perform(get("/api/shipments").param("size", "1"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    void updatesShipment() throws Exception {
        long id = createShipment();

        mockMvc.perform(put("/api/shipments/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SHIPMENT.replace("Calle Ejemplo, 1", "Calle Nueva, 2")
                                .replace("URGENTE", "ESTANDAR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryAddress").value("Calle Nueva, 2"))
                .andExpect(jsonPath("$.serviceType").value("ESTANDAR"));
    }

    @Test
    void doesNotUpdateDeliveredShipment() throws Exception {
        long id = createShipment();
        setStatus(id, "ENTREGADO");

        mockMvc.perform(put("/api/shipments/" + id)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_SHIPMENT))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No se puede modificar un envío ya entregado"));
    }

    @Test
    void deletesOnlyShipmentsNotYetCollected() throws Exception {
        long registered = createShipment();
        long collected = createShipment();
        setStatus(collected, "RECOGIDO");

        mockMvc.perform(delete("/api/shipments/" + registered)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/shipments/" + registered)).andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/shipments/" + collected)).andExpect(status().isConflict());
    }

    @Test
    void answersClearlyToWrongUrls() throws Exception {
        mockMvc.perform(get("/api/shipments/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe ningún envío con id 999999"));
        mockMvc.perform(get("/api/shipments/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Valor no válido en 'id'"));
        mockMvc.perform(get("/api/shipments").param("sort", "noExiste")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/no-existe")).andExpect(status().isNotFound());
    }

    private long createShipment() throws Exception {
        String body = mockMvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_SHIPMENT))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(body, "$.id").longValue();
    }

    /** Fuerza un estado directamente en la base de datos; la API lo permitirá en la fase 3. */
    private void setStatus(long id, String status) {
        jdbcTemplate.update("UPDATE shipments SET status = ? WHERE id = ?", status, id);
    }
}
