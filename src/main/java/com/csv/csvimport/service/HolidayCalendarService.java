package com.csv.csvimport.service;

import com.csv.csvimport.domain.FederalState;
import com.csv.csvimport.domain.Holiday;
import com.csv.csvimport.repository.HolidayRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class HolidayCalendarService {
    private final HolidayRepository repository;
    public HolidayCalendarService(HolidayRepository repository) { this.repository = repository; }

    public List<Holiday> getOrCreate(int year, FederalState state, String municipalityCode) {
        LocalDate from = LocalDate.of(year,1,1), to=LocalDate.of(year,12,31);
        var existing=repository.findByFederalStateAndDateBetween(state,from,to);
        if (!existing.isEmpty()) return existing;
        List<Holiday> holidays=calculate(year,state,municipalityCode);
        return repository.saveAll(holidays);
    }

    public List<Holiday> calculate(int year, FederalState state, String municipalityCode) {
        List<Holiday> result=new ArrayList<>();
        add(result,LocalDate.of(year,1,1),"Neujahr",state,municipalityCode,"PUBLIC");
        add(result,LocalDate.of(year,5,1),"Tag der Arbeit",state,municipalityCode,"PUBLIC");
        add(result,LocalDate.of(year,10,3),"Tag der Deutschen Einheit",state,municipalityCode,"PUBLIC");
        add(result,LocalDate.of(year,12,25),"1. Weihnachtstag",state,municipalityCode,"PUBLIC");
        add(result,LocalDate.of(year,12,26),"2. Weihnachtstag",state,municipalityCode,"PUBLIC");
        LocalDate easter=easterSunday(year);
        add(result,easter.minusDays(2),"Karfreitag",state,municipalityCode,"PUBLIC");
        add(result,easter.plusDays(1),"Ostermontag",state,municipalityCode,"PUBLIC");
        add(result,easter.plusDays(39),"Christi Himmelfahrt",state,municipalityCode,"PUBLIC");

        switch(state) {
            case BADEN_WUERTTEMBERG, BAYERN -> add(result,LocalDate.of(year,1,6),"Heilige Drei Könige",state,municipalityCode,"PUBLIC");
            default -> {}
        }
        if(state==FederalState.BADEN_WUERTTEMBERG||state==FederalState.BAYERN||state==FederalState.HESSEN||state==FederalState.NORDRHEIN_WESTFALEN||state==FederalState.RHEINLAND_PFALZ||state==FederalState.SAARLAND)
            add(result,easter.plusDays(60),"Fronleichnam",state,municipalityCode,"PUBLIC");
        if(state==FederalState.BAYERN||state==FederalState.SAARLAND)
            add(result,LocalDate.of(year,8,15),"Mariä Himmelfahrt",state,municipalityCode,"REGIONAL");
        if(state==FederalState.BAYERN && "09761000".equals(municipalityCode))
            add(result,LocalDate.of(year,8,8),"Augsburger Friedensfest",state,municipalityCode,"MUNICIPAL");
        if(state==FederalState.BERLIN)
            add(result,LocalDate.of(year,3,8),"Internationaler Frauentag",state,municipalityCode,"PUBLIC");
        if(Set.of(FederalState.BRANDENBURG,FederalState.BREMEN,FederalState.HAMBURG,FederalState.MECKLENBURG_VORPOMMERN,FederalState.NIEDERSACHEN,FederalState.SACHSEN,FederalState.SACHSEN_ANHALT,FederalState.SCHLESWIG_HOLSTEIN,FederalState.THUERINGEN).contains(state))
            add(result,LocalDate.of(year,10,31),"Reformationstag",state,municipalityCode,"PUBLIC");
        if(state==FederalState.SACHSEN) {
            LocalDate buess=LocalDate.of(year,11,22);
            while (buess.getDayOfWeek()!=DayOfWeek.WEDNESDAY) buess=buess.minusDays(1);
            add(result,buess,"Buß- und Bettag",state,municipalityCode,"PUBLIC");
        }
        return result;
    }

    private void add(List<Holiday> result,LocalDate date,String name,FederalState state,String municipalityCode,String type){result.add(new Holiday(date,name,state,municipalityCode,type));}

    private static LocalDate easterSunday(int year){
        int a=year%19,b=year/100,c=year%100,d=b/4,e=b%4,f=(b+8)/25,g=(b-f+1)/3,h=(19*a+b-d-g+15)%30,i=c/4,k=c%4,l=(32+2*e+2*i-h-k)%7,m=(a+11*h+22*l)/451;
        int month=(h+l-7*m+114)/31,day=(h+l-7*m+114)%31+1;
        return LocalDate.of(year,month,day);
    }
}
