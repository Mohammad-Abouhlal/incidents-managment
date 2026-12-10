package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="employee_vacation_balance",uniqueConstraints=@UniqueConstraint(name="uk_vacation_employee_year",columnNames={"employee_id","vacation_year"}))
public class EmployeeVacationBalance {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="employee_id") private Employee employee;
    @Column(name="vacation_year",nullable=false) private int vacationYear;
    @Column(nullable=false,precision=5,scale=2) private BigDecimal annualEntitlement;
    @Column(nullable=false,precision=5,scale=2) private BigDecimal carriedOverDays=BigDecimal.ZERO;
    @Column(nullable=false,precision=5,scale=2) private BigDecimal usedDays=BigDecimal.ZERO;
    @Column(nullable=false,precision=5,scale=2) private BigDecimal reservedDays=BigDecimal.ZERO;
    @Version private long version;
    protected EmployeeVacationBalance(){}
    public EmployeeVacationBalance(Employee employee,int year,BigDecimal annualEntitlement,BigDecimal carriedOverDays){if(employee==null||annualEntitlement.compareTo(BigDecimal.ZERO)<0)throw new IllegalArgumentException("Ungültiger Urlaubsanspruch");this.employee=employee;this.vacationYear=year;this.annualEntitlement=annualEntitlement;this.carriedOverDays=carriedOverDays==null?BigDecimal.ZERO:carriedOverDays;}
    public Long getId(){return id;} public Employee getEmployee(){return employee;} public int getVacationYear(){return vacationYear;} public BigDecimal getAnnualEntitlement(){return annualEntitlement;} public BigDecimal getCarriedOverDays(){return carriedOverDays;} public BigDecimal getUsedDays(){return usedDays;} public BigDecimal getReservedDays(){return reservedDays;} public long getVersion(){return version;}
    public BigDecimal availableDays(){return annualEntitlement.add(carriedOverDays).subtract(usedDays).subtract(reservedDays);}
    public void reserve(BigDecimal days){if(days==null||days.compareTo(BigDecimal.ZERO)<0)throw new IllegalArgumentException("Urlaubstage ungültig");if(availableDays().compareTo(days)<0)throw new IllegalArgumentException("Nicht genügend Urlaubstage verfügbar");reservedDays=reservedDays.add(days);} public void approve(BigDecimal days){if(reservedDays.compareTo(days)<0)throw new IllegalArgumentException("Reservierte Urlaubstage fehlen");reservedDays=reservedDays.subtract(days);usedDays=usedDays.add(days);} public void reject(BigDecimal days){release(days);} public void cancel(BigDecimal days){release(days);} private void release(BigDecimal days){if(reservedDays.compareTo(days)>=0)reservedDays=reservedDays.subtract(days);else if(usedDays.compareTo(days)>=0)usedDays=usedDays.subtract(days);else throw new IllegalArgumentException("Urlaubstage können nicht zurückgebucht werden");}
}

