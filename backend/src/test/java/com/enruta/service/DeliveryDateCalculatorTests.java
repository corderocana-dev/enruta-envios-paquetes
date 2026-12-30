package com.enruta.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.enruta.entity.ServiceType;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeliveryDateCalculatorTests {

    private final DeliveryDateCalculator calculator = new DeliveryDateCalculator();

    /** El 7 de enero de 2030 es lunes; el 11, viernes, y el 12, sábado. */
    @ParameterizedTest
    @CsvSource({
            "2030-01-07, URGENTE,  2030-01-08",
            "2030-01-07, ESTANDAR, 2030-01-10",
            "2030-01-11, URGENTE,  2030-01-14",
            "2030-01-11, ESTANDAR, 2030-01-16",
            "2030-01-12, URGENTE,  2030-01-14"
    })
    void skipsWeekends(LocalDate registeredOn, ServiceType serviceType, LocalDate expected) {
        assertThat(calculator.calculate(registeredOn, serviceType)).isEqualTo(expected);
    }
}
