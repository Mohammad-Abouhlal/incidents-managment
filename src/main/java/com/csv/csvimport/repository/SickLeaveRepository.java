package com.csv.csvimport.repository;
import com.csv.csvimport.domain.SickLeave;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SickLeaveRepository extends JpaRepository<SickLeave,Long>{List<SickLeave> findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long employeeId,LocalDate end,LocalDate start);
 List<SickLeave> findByEmployeeIdOrderByStartDateDesc(Long employeeId);
 List<SickLeave> findByEmployeeManagerIdOrderByStartDateDesc(Long managerId);
 List<SickLeave> findByEmployeeDepartmentEntityIdOrderByStartDateDesc(Long departmentId);
 List<SickLeave> findByEmployeeDepartmentEntityIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long departmentId,LocalDate end,LocalDate start);}

