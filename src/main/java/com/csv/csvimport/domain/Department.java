package com.csv.csvimport.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "department")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    protected Department() { }

    public Department(String name, String description) {
        setName(name);
        this.description = description;
    }

    public Department(Long id, String name, String description) {
        this(name, description);
        this.id = id;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Abteilungsname darf nicht leer sein");
        this.name = name.trim();
    }

    public void setDescription(String description) { this.description = description; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Department d && id != null && id.equals(d.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}
