package com.csv.csvimport.repository;
import com.csv.csvimport.domain.EmployeeVacationBalance;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EmployeeVacationBalanceRepository extends JpaRepository<EmployeeVacationBalance,Long>{Optional<EmployeeVacationBalance> findByEmployeeIdAndVacationYear(Long employeeId,int vacationYear);}

