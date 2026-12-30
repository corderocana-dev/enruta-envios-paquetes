package com.enruta.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.enruta.TestDatabaseConfig;
import com.enruta.entity.IncidentType;
import com.enruta.entity.Role;
import com.enruta.entity.ServiceType;
import com.enruta.entity.Shipment;
import com.enruta.entity.ShipmentStatus;
import com.enruta.entity.StatusHistory;
import com.enruta.entity.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;

/** Carga solo la capa de datos, contra un PostgreSQL temporal. Cada test se deshace al terminar. */
@DataJpaTest
@Import(TestDatabaseConfig.class)
class RepositoryTests {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ShipmentRepository shipmentRepository;
    @Autowired
    private StatusHistoryRepository statusHistoryRepository;
    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findsUserByEmailSavedInLowerCase() {
        userRepository.save(newCourier("Ana@Example.com"));
        flushAndClear();

        assertThat(userRepository.findByEmail("ana@example.com")).isPresent();
    }

    @Test
    void savesShipmentAsRegisteredAndFindsItByTrackingCode() {
        shipmentRepository.save(newShipment("TEST-1"));
        flushAndClear();

        Shipment found = shipmentRepository.findByTrackingCode("TEST-1").orElseThrow();

        assertThat(found.getStatus()).isEqualTo(ShipmentStatus.REGISTRADO);
        assertThat(found.getWeightKg()).isEqualByComparingTo("2.50");
        assertThat(found.getCourier()).isNull();
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void findsOnlyShipmentsOfTheGivenCourier() {
        User ana = userRepository.save(newCourier("ana@example.com"));
        User luis = userRepository.save(newCourier("luis@example.com"));
        saveAssigned("TEST-1", ana);
        saveAssigned("TEST-2", luis);
        flushAndClear();

        assertThat(shipmentRepository.findByCourierId(ana.getId(), PageRequest.of(0, 10)))
                .extracting(Shipment::getTrackingCode)
                .containsExactly("TEST-1");
    }

    @Test
    void returnsHistoryFromOldestToNewest() {
        Shipment shipment = shipmentRepository.save(newShipment("TEST-1"));
        saveHistory(shipment, ShipmentStatus.REGISTRADO, null);
        saveHistory(shipment, ShipmentStatus.INCIDENCIA, IncidentType.AUSENTE);
        flushAndClear();

        assertThat(statusHistoryRepository.findByShipmentIdOrderByChangedAtAscIdAsc(shipment.getId()))
                .extracting(StatusHistory::getStatus)
                .containsExactly(ShipmentStatus.REGISTRADO, ShipmentStatus.INCIDENCIA);
    }

    @Test
    void rejectsIncidentWithoutReason() {
        Shipment shipment = shipmentRepository.save(newShipment("TEST-1"));

        assertThatThrownBy(() -> saveHistory(shipment, ShipmentStatus.INCIDENCIA, null))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("chk_history_incident_reason");
    }

    private User newCourier(String email) {
        return new User("Repartidor de prueba", email, "hash-de-prueba", Role.REPARTIDOR);
    }

    private Shipment newShipment(String trackingCode) {
        Shipment shipment = new Shipment(trackingCode, ServiceType.ESTANDAR, LocalDate.of(2030, 1, 15));
        shipment.setSenderName("Tienda de prueba");
        shipment.setRecipientName("Cliente de prueba");
        shipment.setDeliveryAddress("Calle Ejemplo, 1");
        shipment.setPostalCode("41001");
        shipment.setCity("Sevilla");
        shipment.setWeightKg(new BigDecimal("2.50"));
        return shipment;
    }

    private void saveAssigned(String trackingCode, User courier) {
        Shipment shipment = newShipment(trackingCode);
        shipment.setCourier(courier);
        shipmentRepository.save(shipment);
    }

    private void saveHistory(Shipment shipment, ShipmentStatus status, IncidentType incidentType) {
        statusHistoryRepository.saveAndFlush(new StatusHistory(shipment, status, incidentType, null, null));
    }

    /** Envía los cambios y vacía la memoria de JPA, para que la lectura vaya de verdad a la base de datos. */
    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
