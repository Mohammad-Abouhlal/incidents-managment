package com.csv.csvimport.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "customer")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String email;

    private String phoneNumber;

    @Column(nullable = false)
    private boolean active = true;

    protected Customer() { }

    public Customer(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Kundenname darf nicht leer sein");
        this.name = name.trim();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public boolean isActive() { return active; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Kundenname darf nicht leer sein");
        this.name = name.trim();
    }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setActive(boolean active) { this.active = active; }
}
