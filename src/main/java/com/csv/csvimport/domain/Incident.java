package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "incident")
public class Incident {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reported_by_id")
    private Employee reportedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private Employee assignedTo;

    @Column(nullable = false, length = 255)
    private String insuranceCompany;
    @Column(length = 100)
    private String insuranceNumber;
    @Column(length = 100)
    private String claimNumber;
    @Column(nullable = false)
    private LocalDate accidentDate;
    @Column(nullable = false, length = 500)
    private String accidentLocation;
    @Column(nullable = false, length = 2000)
    private String damagedDescription;
    @Column(length = 100)
    private String vehicleRegistration;
    @Column(length = 100)
    private String vehicleManufacturer;
    @Column(length = 100)
    private String vehicleModel;
    @Column(length = 3000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IncidentStatus status = IncidentStatus.OPEN;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    private Instant completedAt;

    protected Incident() {}

    public Incident(Department department, Employee reportedBy, String insuranceCompany,
                    String insuranceNumber, String claimNumber, LocalDate accidentDate,
                    String accidentLocation, String damagedDescription, String vehicleRegistration,
                    String vehicleManufacturer, String vehicleModel, String description) {
        if (department == null || reportedBy == null) throw new IllegalArgumentException("Abteilung und Melder sind erforderlich");
        if (insuranceCompany == null || insuranceCompany.isBlank()) throw new IllegalArgumentException("Versicherung ist erforderlich");
        if (accidentDate == null) throw new IllegalArgumentException("Unfalldatum ist erforderlich");
        if (accidentLocation == null || accidentLocation.isBlank()) throw new IllegalArgumentException("Unfallort ist erforderlich");
        if (damagedDescription == null || damagedDescription.isBlank()) throw new IllegalArgumentException("Beschädigung ist erforderlich");
        this.department = department;
        this.reportedBy = reportedBy;
        this.insuranceCompany = insuranceCompany.trim();
        this.insuranceNumber = trimToNull(insuranceNumber);
        this.claimNumber = trimToNull(claimNumber);
        this.accidentDate = accidentDate;
        this.accidentLocation = accidentLocation.trim();
        this.damagedDescription = damagedDescription.trim();
        this.vehicleRegistration = trimToNull(vehicleRegistration);
        this.vehicleManufacturer = trimToNull(vehicleManufacturer);
        this.vehicleModel = trimToNull(vehicleModel);
        this.description = trimToNull(description);
    }

    public Long getId() { return id; }
    public Department getDepartment() { return department; }
    public Employee getReportedBy() { return reportedBy; }
    public Employee getAssignedTo() { return assignedTo; }
    public String getInsuranceCompany() { return insuranceCompany; }
    public String getInsuranceNumber() { return insuranceNumber; }
    public String getClaimNumber() { return claimNumber; }
    public LocalDate getAccidentDate() { return accidentDate; }
    public String getAccidentLocation() { return accidentLocation; }
    public String getDamagedDescription() { return damagedDescription; }
    public String getVehicleRegistration() { return vehicleRegistration; }
    public String getVehicleManufacturer() { return vehicleManufacturer; }
    public String getVehicleModel() { return vehicleModel; }
    public String getDescription() { return description; }
    public IncidentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getCompletedAt() { return completedAt; }

    public void update(String insuranceCompany, String insuranceNumber, String claimNumber, LocalDate accidentDate,
                       String accidentLocation, String damagedDescription, String vehicleRegistration,
                       String vehicleManufacturer, String vehicleModel, String description) {
        if (status == IncidentStatus.COMPLETED || status == IncidentStatus.CANCELLED)
            throw new IllegalStateException("Abgeschlossene oder stornierte Incidents können nicht bearbeitet werden");
        if (insuranceCompany == null || insuranceCompany.isBlank()) throw new IllegalArgumentException("Versicherung ist erforderlich");
        if (accidentDate == null) throw new IllegalArgumentException("Unfalldatum ist erforderlich");
        if (accidentLocation == null || accidentLocation.isBlank()) throw new IllegalArgumentException("Unfallort ist erforderlich");
        if (damagedDescription == null || damagedDescription.isBlank()) throw new IllegalArgumentException("Beschädigung ist erforderlich");
        this.insuranceCompany = insuranceCompany.trim();
        this.insuranceNumber = trimToNull(insuranceNumber);
        this.claimNumber = trimToNull(claimNumber);
        this.accidentDate = accidentDate;
        this.accidentLocation = accidentLocation.trim();
        this.damagedDescription = damagedDescription.trim();
        this.vehicleRegistration = trimToNull(vehicleRegistration);
        this.vehicleManufacturer = trimToNull(vehicleManufacturer);
        this.vehicleModel = trimToNull(vehicleModel);
        this.description = trimToNull(description);
    }

    public void assign(Employee employee) {
        if (status == IncidentStatus.COMPLETED || status == IncidentStatus.CANCELLED)
            throw new IllegalStateException("Abgeschlossene oder stornierte Incidents können nicht zugewiesen werden");
        if (employee != null && (employee.getDepartmentEntity() == null ||
                !employee.getDepartmentEntity().getId().equals(department.getId())))
            throw new IllegalArgumentException("Mitarbeiter gehört nicht zu dieser Abteilung");
        this.assignedTo = employee;
        if (status == IncidentStatus.OPEN) status = IncidentStatus.IN_PROGRESS;
    }

    public void complete(Employee employee) {
        assign(employee);
        status = IncidentStatus.COMPLETED;
        completedAt = Instant.now();
    }

    public void cancel() {
        if (status == IncidentStatus.COMPLETED) throw new IllegalStateException("Abgeschlossene Incidents können nicht storniert werden");
        status = IncidentStatus.CANCELLED;
    }

    @PrePersist void onCreate() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }

    private static String trimToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
