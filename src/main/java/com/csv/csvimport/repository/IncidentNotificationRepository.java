package com.csv.csvimport.repository;

import com.csv.csvimport.domain.IncidentNotification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentNotificationRepository extends JpaRepository<IncidentNotification, Long> {
    List<IncidentNotification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
    long countByRecipientIdAndReadAtIsNull(Long recipientId);
    Optional<IncidentNotification> findByIdAndRecipientId(Long id, Long recipientId);
}

