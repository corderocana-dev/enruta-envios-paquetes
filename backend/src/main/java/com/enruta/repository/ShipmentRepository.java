package com.enruta.repository;

import com.enruta.entity.Shipment;
import com.enruta.entity.ShipmentStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring genera la consulta SQL a partir del nombre de cada método. */
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingCode(String trackingCode);

    boolean existsByTrackingCode(String trackingCode);

    /** Con ENTREGADO, indica si al repartidor le queda algún envío pendiente. */
    boolean existsByCourierIdAndStatusNot(Long courierId, ShipmentStatus status);

    // EntityGraph trae el repartidor en la misma consulta y evita una consulta extra por envío (N+1)
    @Override
    @EntityGraph(attributePaths = "courier")
    Page<Shipment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "courier")
    Page<Shipment> findByStatus(ShipmentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "courier")
    Page<Shipment> findByCourierId(Long courierId, Pageable pageable);
}
