package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "incident_notification")
public class IncidentNotification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id")
    private Employee recipient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id")
    private Incident incident;

    @Column(nullable = false, length = 255)
    private String title;
    @Column(nullable = false, length = 1000)
    private String message;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    private Instant readAt;

    protected IncidentNotification() {}

    public IncidentNotification(Employee recipient, Incident incident, String title, String message) {
        this.recipient = recipient;
        this.incident = incident;
        this.title = title;
        this.message = message;
    }

    public Long getId() { return id; }
    public Employee getRecipient() { return recipient; }
    public Incident getIncident() { return incident; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReadAt() { return readAt; }
    public boolean isRead() { return readAt != null; }
    public void markRead() { if (readAt == null) readAt = Instant.now(); }

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}

