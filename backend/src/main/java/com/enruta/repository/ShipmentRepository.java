package com.enruta.repository;

import com.enruta.entity.Shipment;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring genera la consulta SQL a partir del nombre de cada método. */
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingCode(String trackingCode);

    Page<Shipment> findByCourierId(Long courierId, Pageable pageable);
}
