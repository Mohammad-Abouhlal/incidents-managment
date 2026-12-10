package com.csv.csvimport;

import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.domain.ZeitErfassung;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("ZeitErfassung-Domain: Arbeitsdauer und fachliche Zeitgrenzen")
class ZeitErfassungTest {
    @Test
    @DisplayName("acht Stunden werden aus neun Stunden Brutto minus einer Stunde Pause berechnet")
    void calculatesWorkedMinutes() {
        Employee employee = new Employee(1L, "E1");

        ZeitErfassung record = new ZeitErfassung(employee,
                LocalDate.of(2026, 1, 5), LocalTime.of(8, 0), LocalTime.of(17, 0), 60);

        assertEquals(480, record.getWorkedMinutes());
    }

    @Test
    @DisplayName("Endzeit vor Startzeit und Pause größer als Arbeitszeit werden abgelehnt")
    void rejectsInvalidTimesAndBreak() {
        Employee employee = new Employee(1L, "E1");

        assertThrows(IllegalArgumentException.class,
                () -> new ZeitErfassung(employee, LocalDate.now(), LocalTime.of(17, 0), LocalTime.of(8, 0), 0));
        assertThrows(IllegalArgumentException.class,
                () -> new ZeitErfassung(employee, LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(9, 0), 61));
    }
}
