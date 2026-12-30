package com.enruta;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;

/** Base de datos temporal para los tests: se crea al empezar y se destruye al terminar. */
@TestConfiguration(proxyBeanMethods = false)
public class TestDatabaseConfig {

    /** {@code @ServiceConnection} pasa a Spring la URL, el usuario y la clave del contenedor. */
    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:17-alpine");
    }
}
