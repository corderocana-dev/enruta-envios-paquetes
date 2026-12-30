package com.enruta.exception;

/** La petición es correcta, pero incumple una regla del negocio: la API responde 409. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
