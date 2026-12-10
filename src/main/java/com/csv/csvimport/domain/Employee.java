package com.csv.csvimport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
public class Employee {
    @Id
    private Long id;

    @Column(nullable = false, unique = true)
    private String personalNumber;

    private String firstName;
    private String lastName;

    @Column(unique = true)
    private String email;

    private String department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department departmentEntity;

    @Column(precision = 12, scale = 2)
    private BigDecimal salary;

    private LocalDate dateOfJoining;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmployeeStatus status = EmployeeStatus.ACTIVE;

    private String address;
    private String phoneNumber;
    private String jobTitle;
    private LocalDate birthDate;

    @Column(name = "language", nullable = false)
    private String language = "333, Deutsch";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @OneToMany(mappedBy = "manager")
    private final List<Employee> directReports = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_location_id")
    private WorkLocation workLocation;

    @Version
    private long version;

    protected Employee() { }

    public Employee(Long id, String personalNumber) {
        if (id == null) throw new IllegalArgumentException("Mitarbeiter-ID darf nicht leer sein");
        if (personalNumber == null || personalNumber.isBlank()) throw new IllegalArgumentException("Personalnummer darf nicht leer sein");
        this.id = id;
        this.personalNumber = personalNumber.trim();
    }

    public Long getId() { return id; }
    public String getPersonalNumber() { return personalNumber; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public Double getSalary() { return salary == null ? null : salary.doubleValue(); }
    public BigDecimal getSalaryDecimal() { return salary; }
    public LocalDate getDateOfJoining() { return dateOfJoining; }
    public String getStatusName() { return status == EmployeeStatus.ACTIVE ? "Active" : "Inactive"; }
    public EmployeeStatus getStatus() { return status; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getJobTitle() { return jobTitle; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getLanguage() { return language; }
    public Employee getManager() { return manager; }
    public List<Employee> getDirectReports() { return List.copyOf(directReports); }
    public Department getDepartmentEntity() { return departmentEntity; }
    public WorkLocation getWorkLocation() { return workLocation; }

    public void setFirstName(String value) { firstName = value; }
    public void setLastName(String value) { lastName = value; }
    public void setEmail(String value) {
        if (value != null && !value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("E-Mail-Adresse ist ungültig");
        email = value;
    }
    public void setDepartment(String value) { department = value; }
    public void setDepartmentEntity(Department value) {
        departmentEntity = value;
        department = value == null ? null : value.getName();
    }
    public void setSalary(BigDecimal value) {
        if (value != null && value.signum() < 0) throw new IllegalArgumentException("Gehalt darf nicht negativ sein");
        salary = value;
    }
    public void setSalary(Double value) { setSalary(value == null ? null : BigDecimal.valueOf(value)); }
    public void setDateOfJoining(LocalDate value) { dateOfJoining = value; }
    public void setStatus(String value) { status = value == null || value.equalsIgnoreCase("Active") ? EmployeeStatus.ACTIVE : EmployeeStatus.INACTIVE; }
    public void setStatus(EmployeeStatus value) {
        if (value == null) throw new IllegalArgumentException("Mitarbeiterstatus darf nicht leer sein");
        status = value;
    }
    public void setAddress(String value) { address = value; }
    public void setPhoneNumber(String value) { phoneNumber = value; }
    public void setJobTitle(String value) { jobTitle = value; }
    public void setBirthDate(LocalDate value) { birthDate = value; }
    public void setLanguage(String value) {
        if (value == null || value.isBlank()) {
            language = "333, Deutsch";
            return;
        }
        String normalized = value.trim();
        if (!List.of("111, Arabisch", "222, Englisch", "333, Deutsch").contains(normalized))
            throw new IllegalArgumentException("Sprache muss 111, Arabisch, 222, Englisch oder 333, Deutsch sein");
        language = normalized;
    }
    public void setWorkLocation(WorkLocation value) { workLocation = value; }

    public void setManager(Employee manager) {
        if (manager == this) throw new IllegalArgumentException("Ein Mitarbeiter kann sich nicht selbst zuweisen");
        Employee candidate = manager;
        while (candidate != null) {
            if (candidate == this) throw new IllegalArgumentException("Zyklische Mitarbeiterhierarchie ist nicht erlaubt");
            candidate = candidate.getManager();
        }
        if (this.manager != null) this.manager.directReports.remove(this);
        this.manager = manager;
        if (manager != null) manager.directReports.add(this);
    }

    @Override
    public boolean equals(Object o) { return o instanceof Employee e && id != null && id.equals(e.id); }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}
