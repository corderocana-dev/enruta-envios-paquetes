package com.enruta.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

/** Genera códigos de seguimiento como ENR7K2MX9QPAB. */
@Component
public class TrackingCodeGenerator {

    private static final String PREFIX = "ENR";
    private static final int RANDOM_LENGTH = 10;
    // Sin 0, O, 1, I ni L, que se confunden al leer una etiqueta o dictar el código por teléfono
    private static final String ALPHABET = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";

    // SecureRandom no es predecible: a partir de un código no se pueden deducir otros
    private final SecureRandom random = new SecureRandom();

    public String generate() {
        StringBuilder code = new StringBuilder(PREFIX);
        for (int i = 0; i < RANDOM_LENGTH; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}
