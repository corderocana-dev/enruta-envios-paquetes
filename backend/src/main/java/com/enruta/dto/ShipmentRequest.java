package com.enruta.dto;

import com.enruta.entity.ServiceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Datos que envía el cliente para crear o modificar un envío. */
public record ShipmentRequest(
        @NotBlank(message = "El remitente es obligatorio")
        @Size(max = 120, message = "El remitente no puede superar los 120 caracteres")
        String senderName,

        @NotBlank(message = "El destinatario es obligatorio")
        @Size(max = 120, message = "El destinatario no puede superar los 120 caracteres")
        String recipientName,

        @Pattern(regexp = "\\+?[0-9 ]{9,19}", message = "El teléfono no es válido")
        String recipientPhone,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres")
        String deliveryAddress,

        @NotNull(message = "El código postal es obligatorio")
        @Pattern(regexp = "[0-9]{5}", message = "El código postal debe tener 5 cifras")
        String postalCode,

        @NotBlank(message = "La ciudad es obligatoria")
        @Size(max = 100, message = "La ciudad no puede superar los 100 caracteres")
        String city,

        @NotNull(message = "El peso es obligatorio")
        @DecimalMin(value = "0.01", message = "El peso debe ser mayor que 0")
        @Digits(integer = 4, fraction = 2, message = "El peso admite hasta 4 cifras enteras y 2 decimales")
        BigDecimal weightKg,

        @NotNull(message = "El tipo de servicio es obligatorio")
        ServiceType serviceType
) {
}
