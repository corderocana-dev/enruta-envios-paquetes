package com.enruta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación.
 * Spring busca componentes (controladores, servicios...) en este paquete y en todos los que cuelgan de él.
 */
@SpringBootApplication
public class EnrutaApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnrutaApplication.class, args);
    }
}
