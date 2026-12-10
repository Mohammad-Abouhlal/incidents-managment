package com.csv.csvimport.service;
import com.csv.csvimport.domain.*;import com.csv.csvimport.repository.*;import java.math.BigDecimal;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service
public class LeaveApprovalService {
 private final LeaveRequestRepository requests;private final EmployeeVacationBalanceRepository balances;private final LeaveApprovalHistoryRepository histories;private final VacationDayCalculator calculator;
 public LeaveApprovalService(LeaveRequestRepository requests,EmployeeVacationBalanceRepository balances,LeaveApprovalHistoryRepository histories,VacationDayCalculator calculator){this.requests=requests;this.balances=balances;this.histories=histories;this.calculator=calculator;}
 @Transactional
 public LeaveRequest create(Employee employee,String comment){throw new UnsupportedOperationException("Use create(employee,start,end,comment)");}
 @Transactional
 public LeaveRequest create(Employee employee,java.time.LocalDate start,java.time.LocalDate end,String comment){
  if(employee.getStatus()!=EmployeeStatus.ACTIVE)throw new IllegalArgumentException("Inaktive Mitarbeiter können keinen Urlaub beantragen");
  if(!requests.findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(employee.getId(),LeaveStatus.WAITING_FOR_APPROVAL,end,start).isEmpty())throw new IllegalArgumentException("Urlaubsantrag überschneidet sich");
  LeaveRequest request=new LeaveRequest(employee,start,end,comment);BigDecimal days=calculator.calculate(start,end,employee);request.setLeaveDays(days);
  EmployeeVacationBalance balance=balances.findByEmployeeIdAndVacationYear(employee.getId(),start.getYear()).orElseThrow(()->new IllegalStateException("Urlaubsanspruch fehlt"));balance.reserve(days);balances.save(balance);
  request=requests.save(request);histories.save(new LeaveApprovalHistory(request,employee,employee.getManager(),LeaveStatus.WAITING_FOR_APPROVAL,LeaveStatus.WAITING_FOR_APPROVAL,comment));return request;
 }
 @Transactional public LeaveRequest approve(Long id,Employee approver){LeaveRequest r=requests.findById(id).orElseThrow();if(approver.getId().equals(r.getEmployee().getId()))throw new IllegalArgumentException("Selbstgenehmigung ist nicht erlaubt");if(r.getEmployee().getManager()==null||!r.getEmployee().getManager().getId().equals(approver.getId()))throw new IllegalArgumentException("Nur der direkte Vorgesetzte darf entscheiden");LeaveStatus previous=r.getStatus();r.approve(approver);EmployeeVacationBalance b=balances.findByEmployeeIdAndVacationYear(r.getEmployee().getId(),r.getStartDate().getYear()).orElseThrow();b.approve(r.getLeaveDays());balances.save(b);histories.save(new LeaveApprovalHistory(r,r.getEmployee(),approver,previous,LeaveStatus.APPROVED,null));return requests.save(r);}
 @Transactional public LeaveRequest reject(Long id,Employee approver,String comment){LeaveRequest r=requests.findById(id).orElseThrow();if(r.getEmployee().getManager()==null||!r.getEmployee().getManager().getId().equals(approver.getId()))throw new IllegalArgumentException("Nur der direkte Vorgesetzte darf entscheiden");LeaveStatus previous=r.getStatus();r.reject(approver,comment);EmployeeVacationBalance b=balances.findByEmployeeIdAndVacationYear(r.getEmployee().getId(),r.getStartDate().getYear()).orElseThrow();b.reject(r.getLeaveDays());balances.save(b);histories.save(new LeaveApprovalHistory(r,r.getEmployee(),approver,previous,LeaveStatus.REJECTED,comment));return requests.save(r);}
 @Transactional public LeaveRequest cancel(Long id){LeaveRequest r=requests.findById(id).orElseThrow();LeaveStatus previous=r.getStatus();r.cancel();EmployeeVacationBalance b=balances.findByEmployeeIdAndVacationYear(r.getEmployee().getId(),r.getStartDate().getYear()).orElseThrow();b.cancel(r.getLeaveDays());balances.save(b);histories.save(new LeaveApprovalHistory(r,r.getEmployee(),null,previous,LeaveStatus.CANCELLED,null));return requests.save(r);}
}

