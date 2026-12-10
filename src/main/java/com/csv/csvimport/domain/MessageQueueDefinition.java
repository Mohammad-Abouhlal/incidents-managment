package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "message_queue")
public class MessageQueueDefinition {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "queue_name", nullable = false, unique = true, length = 100)
    private String queueName;

    @Column(name = "routing_key", nullable = false, length = 150)
    private String routingKey;

    @Column(name = "department_id", nullable = false, unique = true)
    private Long departmentId;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MessageQueueDefinition() {}

    public MessageQueueDefinition(String queueName, String routingKey, Long departmentId) {
        this.queueName = queueName;
        this.routingKey = routingKey;
        this.departmentId = departmentId;
    }

    @PrePersist
    void created() { createdAt = Instant.now(); }

    public Long getId() { return id; }
    public String getQueueName() { return queueName; }
    public String getRoutingKey() { return routingKey; }
    public Long getDepartmentId() { return departmentId; }
    public boolean isActive() { return active; }
}

