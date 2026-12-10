package com.csv.csvimport.repository;

import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.domain.EmployeeStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByIdAndPersonalNumber(Long id, String personalNumber);
    Optional<Employee> findByPersonalNumber(String personalNumber);
    Optional<Employee> findByEmailIgnoreCase(String email);
    boolean existsByPersonalNumber(String personalNumber);
    boolean existsByEmailIgnoreCase(String email);
    List<Employee> findByDepartmentIgnoreCase(String department);
    List<Employee> findByManagerId(Long managerId);
    List<Employee> findByDepartmentEntityId(Long departmentId);
    org.springframework.data.domain.Page<Employee> findByDepartmentEntityId(Long departmentId, org.springframework.data.domain.Pageable pageable);

    @Query("""
            SELECT e FROM Employee e
            WHERE e.departmentEntity.id = :departmentId
              AND (:search IS NULL OR
                   LOWER(COALESCE(e.personalNumber, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(e.firstName, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(e.lastName, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(e.email, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(e.jobTitle, '')) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:status IS NULL OR e.status = :status)
              AND (:language IS NULL OR e.language = :language)
            """)
    Page<Employee> searchInDepartment(@Param("departmentId") Long departmentId,
                                      @Param("search") String search,
                                      @Param("status") EmployeeStatus status,
                                      @Param("language") String language,
                                      Pageable pageable);
}
