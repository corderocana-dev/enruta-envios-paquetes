package com.enruta.dto;

import com.enruta.entity.IncidentType;
import com.enruta.entity.ShipmentStatus;
import com.enruta.entity.StatusHistory;
import java.time.Instant;

/** Un cambio de estado, tal como lo devuelve la API. */
public record StatusHistoryResponse(
        ShipmentStatus status,
        IncidentType incidentType,
        String comment,
        UserSummary changedBy,
        Instant changedAt
) {

    public static StatusHistoryResponse from(StatusHistory entry) {
        return new StatusHistoryResponse(
                entry.getStatus(),
                entry.getIncidentType(),
                entry.getComment(),
                UserSummary.from(entry.getChangedBy()),
                entry.getChangedAt());
    }
}
