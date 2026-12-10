package com.csv.csvimport.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="leave_approval_history")
public class LeaveApprovalHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="leave_request_id") private LeaveRequest leaveRequest;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="requested_by_id") private Employee requestedBy;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="approver_id") private Employee approver;
    @Enumerated(EnumType.STRING) private LeaveStatus previousStatus;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private LeaveStatus newStatus;
    @Column(length=2000) private String decisionComment;
    @Column(nullable=false) private Instant changedAt;
    protected LeaveApprovalHistory(){}
    public LeaveApprovalHistory(LeaveRequest request,Employee requestedBy,Employee approver,LeaveStatus previousStatus,LeaveStatus newStatus,String comment){this.leaveRequest=request;this.requestedBy=requestedBy;this.approver=approver;this.previousStatus=previousStatus;this.newStatus=newStatus;this.decisionComment=comment;this.changedAt=Instant.now();}
}

