package com.csv.csvimport.repository;
import com.csv.csvimport.domain.Holiday;
import com.csv.csvimport.domain.FederalState;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HolidayRepository extends JpaRepository<Holiday,Long>{List<Holiday> findByFederalStateAndDateBetween(FederalState state,LocalDate from,LocalDate to);}

