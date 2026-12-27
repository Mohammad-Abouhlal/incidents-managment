package com.incident.repository;
import com.incident.domain.Department;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartmentRepository extends JpaRepository<Department,Long>{Optional<Department> findByNameIgnoreCase(String name);}

