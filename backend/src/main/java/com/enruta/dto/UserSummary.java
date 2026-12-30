package com.enruta.dto;

import com.enruta.entity.User;

/** Lo mínimo de un usuario para mostrarlo dentro de otra respuesta: nunca el email ni la contraseña. */
public record UserSummary(Long id, String fullName) {

    public static UserSummary from(User user) {
        return user == null ? null : new UserSummary(user.getId(), user.getFullName());
    }
}
