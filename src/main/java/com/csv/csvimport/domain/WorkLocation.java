package com.csv.csvimport.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "work_location")
public class WorkLocation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String name;
    private String street;
    private String postalCode;
    private String city;
    @Enumerated(EnumType.STRING) @Column(name="federal_state", nullable=false)
    private FederalState federalState;
    private String municipalityCode;
    @Column(nullable=false) private boolean active = true;

    protected WorkLocation() {}
    public WorkLocation(String name, FederalState federalState) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Standortname darf nicht leer sein");
        if (federalState == null) throw new IllegalArgumentException("Bundesland ist erforderlich");
        this.name=name.trim(); this.federalState=federalState;
    }
    public Long getId(){return id;} public String getName(){return name;} public FederalState getFederalState(){return federalState;} public String getMunicipalityCode(){return municipalityCode;} public boolean isActive(){return active;}
    public void setStreet(String street){this.street=street;} public void setPostalCode(String postalCode){this.postalCode=postalCode;} public void setCity(String city){this.city=city;} public void setMunicipalityCode(String municipalityCode){this.municipalityCode=municipalityCode;} public void setActive(boolean active){this.active=active;}
}

