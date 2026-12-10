package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "zeit_erfassung", uniqueConstraints = @UniqueConstraint(name = "uk_time_employee_date", columnNames = {"employee_id", "work_date"}))
public class ZeitErfassung {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    private LocalTime startTime;
    private LocalTime endTime;

    @Column(nullable = false)
    private int breakMinutes;

    @Column(nullable = false)
    private int workedMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimeRecordStatus status = TimeRecordStatus.DRAFT;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected ZeitErfassung() { }

    public ZeitErfassung(Employee employee, LocalDate workDate, LocalTime startTime, LocalTime endTime, int breakMinutes) {
        if (employee == null || workDate == null || startTime == null || endTime == null)
            throw new IllegalArgumentException("Zeiterfassungsdaten sind unvollständig");
        if (!endTime.isAfter(startTime)) throw new IllegalArgumentException("Endzeit muss nach der Startzeit liegen");
        if (breakMinutes < 0) throw new IllegalArgumentException("Pause darf nicht negativ sein");
        int grossMinutes = (int) Duration.between(startTime, endTime).toMinutes();
        if (breakMinutes > grossMinutes) throw new IllegalArgumentException("Pause darf die Arbeitszeit nicht überschreiten");
        this.employee = employee;
        this.workDate = workDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.breakMinutes = breakMinutes;
        this.workedMinutes = grossMinutes - breakMinutes;
    }

    public static ZeitErfassung clockIn(Employee employee, LocalDate workDate, LocalTime startTime) {
        if (employee == null || workDate == null || startTime == null)
            throw new IllegalArgumentException("Zeiterfassungsdaten sind unvollständig");
        ZeitErfassung record = new ZeitErfassung();
        record.employee = employee;
        record.workDate = workDate;
        record.startTime = startTime;
        return record;
    }

    public void clockOut(LocalTime endTime, int breakMinutes) {
        if (endTime == null || !endTime.isAfter(startTime)) throw new IllegalArgumentException("Endzeit muss nach der Startzeit liegen");
        if (breakMinutes < 0) throw new IllegalArgumentException("Pause darf nicht negativ sein");
        int grossMinutes = (int) Duration.between(startTime, endTime).toMinutes();
        if (breakMinutes > grossMinutes) throw new IllegalArgumentException("Pause darf die Arbeitszeit nicht überschreiten");
        this.endTime = endTime;
        this.breakMinutes = breakMinutes;
        this.workedMinutes = grossMinutes - breakMinutes;
    }

    public Long getId() { return id; }
    public Employee getEmployee() { return employee; }
    public LocalDate getWorkDate() { return workDate; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public int getBreakMinutes() { return breakMinutes; }
    public int getWorkedMinutes() { return workedMinutes; }
    public TimeRecordStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setStatus(TimeRecordStatus status) {
        if (status == null) throw new IllegalArgumentException("Status darf nicht leer sein");
        this.status = status;
    }

    @PrePersist
    void created() { createdAt = Instant.now(); updatedAt = createdAt; }

    @PreUpdate
    void updated() { updatedAt = Instant.now(); }
}
