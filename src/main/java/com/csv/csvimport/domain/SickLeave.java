package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name="sick_leave")
public class SickLeave {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="employee_id") private Employee employee;
    @Column(nullable=false) private LocalDate startDate;
    @Column(nullable=false) private LocalDate endDate;
    @Column(nullable=false,updatable=false) private Instant reportedAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private SickLeaveStatus status=SickLeaveStatus.REPORTED;
    @Column(nullable=false) private boolean certificateRequired;
    protected SickLeave(){}
    public SickLeave(Employee employee,LocalDate startDate,LocalDate endDate){
        if(employee==null||startDate==null||endDate==null)throw new IllegalArgumentException("Krankmeldung ist unvollständig");
        if(endDate.isBefore(startDate))throw new IllegalArgumentException("Enddatum darf nicht vor dem Startdatum liegen");
        this.employee=employee;this.startDate=startDate;this.endDate=endDate;
    }
    public Long getId(){return id;} public Employee getEmployee(){return employee;} public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;} public Instant getReportedAt(){return reportedAt;} public SickLeaveStatus getStatus(){return status;} public boolean isCertificateRequired(){return certificateRequired;}
    public void confirm(boolean certificateRequired){if(status!=SickLeaveStatus.REPORTED)throw new IllegalStateException("Nur gemeldete Krankzeiten können bestätigt werden");this.certificateRequired=certificateRequired;status=SickLeaveStatus.CONFIRMED;} public void cancel(){if(status==SickLeaveStatus.CANCELLED)throw new IllegalStateException("Krankmeldung ist bereits storniert");status=SickLeaveStatus.CANCELLED;}
    @PrePersist void report(){reportedAt=Instant.now();}
}

