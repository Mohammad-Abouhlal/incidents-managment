package com.incident.repository;

import com.incident.domain.MessageQueueDefinition;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageQueueRepository extends JpaRepository<MessageQueueDefinition, Long> {
    List<MessageQueueDefinition> findByActiveTrueOrderByDepartmentId();
    boolean existsByDepartmentId(Long departmentId);
}

