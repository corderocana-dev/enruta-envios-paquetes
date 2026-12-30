package com.enruta.service;

import com.enruta.entity.ServiceType;
import java.time.DayOfWeek;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/** Calcula la fecha prevista de entrega en días laborables, de lunes a viernes. No tiene en cuenta festivos. */
@Component
public class DeliveryDateCalculator {

    public LocalDate calculate(LocalDate registeredOn, ServiceType serviceType) {
        int remainingDays = switch (serviceType) {
            case URGENTE -> 1;
            case ESTANDAR -> 3;
        };
        LocalDate date = registeredOn;
        while (remainingDays > 0) {
            date = date.plusDays(1);
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                remainingDays--;
            }
        }
        return date;
    }
}
