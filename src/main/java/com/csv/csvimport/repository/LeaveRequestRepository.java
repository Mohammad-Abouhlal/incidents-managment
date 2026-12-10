package com.csv.csvimport.repository;
import com.csv.csvimport.domain.LeaveRequest;
import com.csv.csvimport.domain.LeaveStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest,Long>{List<LeaveRequest> findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long employeeId,LeaveStatus status,LocalDate end,LocalDate start);List<LeaveRequest> findByStatus(LeaveStatus status);
 List<LeaveRequest> findByEmployeeIdOrderByStartDateDesc(Long employeeId);
 List<LeaveRequest> findByEmployeeManagerIdOrderByStartDateDesc(Long managerId);
 List<LeaveRequest> findByEmployeeManagerIdAndStatus(Long managerId,LeaveStatus status);
 List<LeaveRequest> findByEmployeeDepartmentEntityIdOrderByStartDateDesc(Long departmentId);
 List<LeaveRequest> findByEmployeeDepartmentEntityIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long departmentId,LeaveStatus status,LocalDate end,LocalDate start);}

