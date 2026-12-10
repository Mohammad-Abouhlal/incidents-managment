package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="holiday", uniqueConstraints=@UniqueConstraint(name="uk_holiday", columnNames={"holiday_date","name","federal_state","municipality_code"}))
public class Holiday {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="holiday_date",nullable=false) private LocalDate date;
    @Column(nullable=false) private String name;
    @Enumerated(EnumType.STRING) @Column(name="federal_state") private FederalState federalState;
    private String municipalityCode;
    @Column(nullable=false) private String holidayType;
    protected Holiday() {}
    public Holiday(LocalDate date,String name,FederalState federalState,String municipalityCode,String holidayType){this.date=date;this.name=name;this.federalState=federalState;this.municipalityCode=municipalityCode;this.holidayType=holidayType;}
    public Long getId(){return id;} public LocalDate getDate(){return date;} public String getName(){return name;} public FederalState getFederalState(){return federalState;} public String getMunicipalityCode(){return municipalityCode;} public String getHolidayType(){return holidayType;}
}

