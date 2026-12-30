package com.enruta.dto;

import com.enruta.entity.User;
import java.time.Instant;

/** Datos de un repartidor que devuelve la API, sin nada relacionado con su contraseña. */
public record CourierResponse(Long id, String fullName, String email, boolean active, Instant createdAt) {

    public static CourierResponse from(User courier) {
        return new CourierResponse(courier.getId(), courier.getFullName(), courier.getEmail(),
                courier.isActive(), courier.getCreatedAt());
    }
}
