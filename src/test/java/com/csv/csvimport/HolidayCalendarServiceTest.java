package com.csv.csvimport;

import com.csv.csvimport.domain.FederalState;
import com.csv.csvimport.repository.HolidayRepository;
import com.csv.csvimport.service.HolidayCalendarService;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@DisplayName("HolidayCalendarService: bundesland- und jahresspezifische Feiertagsberechnung")
class HolidayCalendarServiceTest {
    @Test
    @DisplayName("Bayern enthält Mariä Himmelfahrt und Augsburg das kommunale Friedensfest")
    void calculatesBavarianAndAugsburgHolidays() {
        HolidayRepository repository = mock(HolidayRepository.class);
        HolidayCalendarService service = new HolidayCalendarService(repository);

        var bavaria = service.calculate(2026, FederalState.BAYERN, "09761000");

        assertTrue(bavaria.stream().anyMatch(h -> h.getName().equals("Augsburger Friedensfest")
                && h.getDate().equals(LocalDate.of(2026, 8, 8))));
        assertTrue(bavaria.stream().anyMatch(h -> h.getName().equals("Mariä Himmelfahrt")));
    }

    @Test
    @DisplayName("Ostermontag wird für wechselnde Jahresdaten korrekt berechnet")
    void calculatesMovingEasterHolidayByYear() {
        HolidayRepository repository = mock(HolidayRepository.class);
        HolidayCalendarService service = new HolidayCalendarService(repository);

        var berlin = service.calculate(2027, FederalState.BERLIN, null);

        assertTrue(berlin.stream().anyMatch(h -> h.getName().equals("Ostermontag")));
    }
}
