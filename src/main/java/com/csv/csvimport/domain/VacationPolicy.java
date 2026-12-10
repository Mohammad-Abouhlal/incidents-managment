package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="vacation_policy")
public class VacationPolicy {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(nullable=false,precision=5,scale=2) private BigDecimal defaultAnnualDays;
    @Column(nullable=false) private LocalDate validFrom;
    private LocalDate validUntil;
    @Column(nullable=false) private boolean active=true;
    protected VacationPolicy(){}
    public VacationPolicy(String name,BigDecimal defaultAnnualDays,LocalDate validFrom){if(defaultAnnualDays==null||defaultAnnualDays.compareTo(BigDecimal.ZERO)<=0)throw new IllegalArgumentException("Urlaubsanspruch muss positiv sein");this.name=name;this.defaultAnnualDays=defaultAnnualDays;this.validFrom=validFrom;}
    public Long getId(){return id;} public String getName(){return name;} public BigDecimal getDefaultAnnualDays(){return defaultAnnualDays;} public LocalDate getValidFrom(){return validFrom;} public LocalDate getValidUntil(){return validUntil;} public boolean isActive(){return active;}
    public void setValidUntil(LocalDate validUntil){this.validUntil=validUntil;} public void setActive(boolean active){this.active=active;}
}

