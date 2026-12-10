package com.csv.csvimport.repository;
import com.csv.csvimport.domain.VacationPolicy;import java.util.Optional;import org.springframework.data.jpa.repository.JpaRepository;
public interface VacationPolicyRepository extends JpaRepository<VacationPolicy,Long>{Optional<VacationPolicy> findFirstByActiveTrueOrderByValidFromDesc();}

