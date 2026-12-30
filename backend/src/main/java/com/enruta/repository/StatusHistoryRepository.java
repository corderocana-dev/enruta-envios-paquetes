package com.enruta.repository;

import com.enruta.entity.StatusHistory;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {

    /** Del más antiguo al más reciente; el id desempata si dos cambios coinciden en fecha. */
    @EntityGraph(attributePaths = "changedBy")
    List<StatusHistory> findByShipmentIdOrderByChangedAtAscIdAsc(Long shipmentId);

    void deleteByShipmentId(Long shipmentId);
}
