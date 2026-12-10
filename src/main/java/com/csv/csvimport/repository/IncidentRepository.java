package com.csv.csvimport.repository;

import com.csv.csvimport.domain.Incident;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    List<Incident> findByDepartmentIdOrderByCreatedAtDesc(Long departmentId);
    Optional<Incident> findByIdAndDepartmentId(Long id, Long departmentId);
}

