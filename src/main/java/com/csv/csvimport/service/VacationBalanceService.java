package com.csv.csvimport.service;
import com.csv.csvimport.domain.*;import com.csv.csvimport.repository.*;import java.math.BigDecimal;import java.time.LocalDate;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service
public class VacationBalanceService {
 private final EmployeeVacationBalanceRepository balances; private final VacationPolicyRepository policies;
 public VacationBalanceService(EmployeeVacationBalanceRepository balances,VacationPolicyRepository policies){this.balances=balances;this.policies=policies;}
 @Transactional
 public EmployeeVacationBalance ensureBalance(Employee employee,int year){return balances.findByEmployeeIdAndVacationYear(employee.getId(),year).orElseGet(()->balances.save(new EmployeeVacationBalance(employee,year,policies.findFirstByActiveTrueOrderByValidFromDesc().map(VacationPolicy::getDefaultAnnualDays).orElse(BigDecimal.valueOf(30)),BigDecimal.ZERO)));}
 @Transactional public void reserve(EmployeeVacationBalance balance,BigDecimal days){balance.reserve(days);balances.save(balance);} 
 @Transactional public void approve(EmployeeVacationBalance balance,BigDecimal days){balance.approve(days);balances.save(balance);} 
 @Transactional public void reject(EmployeeVacationBalance balance,BigDecimal days){balance.reject(days);balances.save(balance);} 
 @Transactional public void cancel(EmployeeVacationBalance balance,BigDecimal days){balance.cancel(days);balances.save(balance);}
}

