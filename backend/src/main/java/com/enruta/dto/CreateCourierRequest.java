package com.enruta.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos para dar de alta a un repartidor. */
public record CreateCourierRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
        String fullName,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido")
        @Size(max = 255, message = "El email no puede superar los 255 caracteres")
        String email,

        // BCrypt admite 72 bytes como máximo; los caracteres ASCII ocupan uno cada uno
        @NotNull(message = "La contraseña es obligatoria")
        @Pattern(regexp = "[\\x20-\\x7E]{8,72}",
                message = "La contraseña debe tener entre 8 y 72 caracteres, sin tildes ni ñ")
        String password
) {

    /** El toString automático incluiría la contraseña y podría acabar en un log. */
    @Override
    public String toString() {
        return "CreateCourierRequest[fullName=" + fullName + ", email=" + email + "]";
    }
}
