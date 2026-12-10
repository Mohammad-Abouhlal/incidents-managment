package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name="leave_request")
public class LeaveRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="employee_id") private Employee employee;
    @Column(nullable=false) private LocalDate startDate;
    @Column(nullable=false) private LocalDate endDate;
    @Column(precision=5,scale=2) private BigDecimal leaveDays;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private LeaveStatus status=LeaveStatus.WAITING_FOR_APPROVAL;
    @Column(name="comment_text", length=2000) private String comment;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="approver_id") private Employee approver;
    @Column(nullable=false,updatable=false) private Instant createdAt;
    @Column(nullable=false) private Instant updatedAt;
    @Version private long version;

    protected LeaveRequest(){}
    public LeaveRequest(Employee employee,LocalDate startDate,LocalDate endDate,String comment){
        if(employee==null||startDate==null||endDate==null) throw new IllegalArgumentException("Urlaubsantrag ist unvollständig");
        if(endDate.isBefore(startDate)) throw new IllegalArgumentException("Enddatum darf nicht vor dem Startdatum liegen");
        this.employee=employee;this.startDate=startDate;this.endDate=endDate;this.comment=comment;
    }
    public Long getId(){return id;} public Employee getEmployee(){return employee;} public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;} public BigDecimal getLeaveDays(){return leaveDays;} public LeaveStatus getStatus(){return status;} public String getComment(){return comment;} public Employee getApprover(){return approver;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public long getVersion(){return version;}
    public void setLeaveDays(BigDecimal leaveDays){if(leaveDays.compareTo(BigDecimal.ZERO)<0)throw new IllegalArgumentException("Urlaubstage dürfen nicht negativ sein");this.leaveDays=leaveDays;}
    public void approve(Employee approver){transition(LeaveStatus.APPROVED,approver);}
    public void reject(Employee approver,String comment){this.comment=comment;transition(LeaveStatus.REJECTED,approver);}
    public void cancel(){transition(LeaveStatus.CANCELLED,approver);}
    private void transition(LeaveStatus next,Employee approver){
        if(status!=LeaveStatus.WAITING_FOR_APPROVAL) throw new IllegalStateException("Nur ausstehende Urlaubsanträge können entschieden werden");
        if(next==LeaveStatus.CANCELLED){status=next;return;} if(approver==null)throw new IllegalArgumentException("Genehmiger ist erforderlich");this.approver=approver;status=next;
    }
    @PrePersist void created(){createdAt=updatedAt=Instant.now();} @PreUpdate void updated(){updatedAt=Instant.now();}
}
