package com.enruta.dto;

import jakarta.validation.constraints.NotNull;

/** Repartidor al que se asigna un envío. */
public record AssignCourierRequest(
        @NotNull(message = "El repartidor es obligatorio")
        Long courierId
) {
}
