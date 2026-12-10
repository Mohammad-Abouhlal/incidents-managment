package com.csv.csvimport.service;
import com.csv.csvimport.domain.*;import com.csv.csvimport.repository.HolidayRepository;import java.math.*;import java.time.*;import java.util.Set;
import org.springframework.stereotype.Component;
@Component
public class VacationDayCalculator {
    private final HolidayRepository holidays;
    public VacationDayCalculator(HolidayRepository holidays){this.holidays=holidays;}
    public BigDecimal calculate(LocalDate start,LocalDate end,Employee employee){
        if(start==null||end==null||end.isBefore(start))throw new IllegalArgumentException("Ungültiger Urlaubszeitraum");
        Set<DayOfWeek> workdays=Set.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY,DayOfWeek.FRIDAY);
        FederalState state=employee.getWorkLocation()==null?FederalState.BERLIN:employee.getWorkLocation().getFederalState();
        var holidayDates=holidays.findByFederalStateAndDateBetween(state,start,end).stream().map(Holiday::getDate).collect(java.util.stream.Collectors.toSet());
        BigDecimal days=BigDecimal.ZERO;for(LocalDate d=start;!d.isAfter(end);d=d.plusDays(1)){if(workdays.contains(d.getDayOfWeek())&&!holidayDates.contains(d))days=days.add(BigDecimal.ONE);}return days;
    }
}
