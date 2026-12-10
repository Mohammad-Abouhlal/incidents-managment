package com.csv.csvimport.repository;
import com.csv.csvimport.domain.ZeitErfassung;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ZeitErfassungRepository extends JpaRepository<ZeitErfassung,Long>{List<ZeitErfassung> findByEmployeeIdAndWorkDateBetween(Long employeeId,LocalDate from,LocalDate to);
    java.util.Optional<ZeitErfassung> findByEmployeeIdAndWorkDate(Long employeeId,LocalDate workDate);
    List<ZeitErfassung> findByEmployeeDepartmentEntityIdAndWorkDate(Long departmentId,LocalDate workDate);}

