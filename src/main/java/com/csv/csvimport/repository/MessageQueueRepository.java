package com.csv.csvimport.repository;

import com.csv.csvimport.domain.MessageQueueDefinition;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageQueueRepository extends JpaRepository<MessageQueueDefinition, Long> {
    List<MessageQueueDefinition> findByActiveTrueOrderByDepartmentId();
    boolean existsByDepartmentId(Long departmentId);
}

