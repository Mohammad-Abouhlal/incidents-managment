package com.incident.repository;
import com.incident.domain.Holiday;
import com.incident.domain.FederalState;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HolidayRepository extends JpaRepository<Holiday,Long>{List<Holiday> findByFederalStateAndDateBetween(FederalState state,LocalDate from,LocalDate to);}

