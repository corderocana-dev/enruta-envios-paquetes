package com.enruta.dto;

import com.enruta.entity.ServiceType;
import com.enruta.entity.Shipment;
import com.enruta.entity.ShipmentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Datos de un envío que devuelve la API. */
public record ShipmentResponse(
        Long id,
        String trackingCode,
        String senderName,
        String recipientName,
        String recipientPhone,
        String deliveryAddress,
        String postalCode,
        String city,
        BigDecimal weightKg,
        ServiceType serviceType,
        ShipmentStatus status,
        UserSummary courier,
        LocalDate expectedDeliveryDate,
        Instant createdAt,
        Instant updatedAt
) {

    public static ShipmentResponse from(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getTrackingCode(),
                shipment.getSenderName(),
                shipment.getRecipientName(),
                shipment.getRecipientPhone(),
                shipment.getDeliveryAddress(),
                shipment.getPostalCode(),
                shipment.getCity(),
                shipment.getWeightKg(),
                shipment.getServiceType(),
                shipment.getStatus(),
                UserSummary.from(shipment.getCourier()),
                shipment.getExpectedDeliveryDate(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt());
    }
}
