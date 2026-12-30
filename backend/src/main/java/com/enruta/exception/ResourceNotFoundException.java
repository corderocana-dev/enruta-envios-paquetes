package com.enruta.exception;

/** Lo que se busca no existe: la API responde 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
