package com.csv.csvimport.api;

import com.csv.csvimport.domain.*;
import com.csv.csvimport.repository.*;
import com.csv.csvimport.security.CurrentUser;
import com.csv.csvimport.service.LeaveApprovalService;
import com.csv.csvimport.service.VacationBalanceService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveController {
    private final LeaveApprovalService service;
    private final LeaveRequestRepository requests;
    private final VacationBalanceService balances;
    private final CurrentUser currentUser;

    public LeaveController(LeaveApprovalService service, LeaveRequestRepository requests,
                           VacationBalanceService balances, CurrentUser currentUser) {
        this.service = service;
        this.requests = requests;
        this.balances = balances;
        this.currentUser = currentUser;
    }

    public record LeaveCreateRequest(LocalDate startDate, LocalDate endDate, String comment) {}

    public record LeaveResponse(Long id, Long employeeId, String employeeName, LocalDate startDate, LocalDate endDate,
                                java.math.BigDecimal leaveDays, LeaveStatus status, String comment) {}

    @PostMapping
    public ResponseEntity<LeaveResponse> create(@RequestBody LeaveCreateRequest request, @AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentUser.employee(jwt);
        if (request.startDate() == null || request.endDate() == null)
            throw new IllegalArgumentException("Start- und Enddatum sind erforderlich");
        if (request.startDate().getYear() != request.endDate().getYear())
            throw new IllegalArgumentException("Urlaubsanträge dürfen nicht über den Jahreswechsel gehen");
        balances.ensureBalance(employee, request.startDate().getYear());
        LeaveRequest r = service.create(employee, request.startDate(), request.endDate(), request.comment());
        return ResponseEntity.status(HttpStatus.CREATED).body(to(r));
    }

    @GetMapping("/my")
    public List<LeaveResponse> my(@AuthenticationPrincipal Jwt jwt) {
        return requests.findByEmployeeIdOrderByStartDateDesc(currentUser.employee(jwt).getId()).stream().map(this::to).toList();
    }

    @GetMapping("/pending-approval")
    public List<LeaveResponse> pending(@AuthenticationPrincipal Jwt jwt) {
        requireManager(jwt);
        return requests.findByEmployeeManagerIdAndStatus(currentUser.employee(jwt).getId(), LeaveStatus.WAITING_FOR_APPROVAL)
                .stream().map(this::to).toList();
    }

    /** Alle Urlaubsanträge der direkten Mitarbeiter – nur für Führungskräfte. */
    @GetMapping("/team")
    public List<LeaveResponse> team(@AuthenticationPrincipal Jwt jwt) {
        requireManager(jwt);
        return requests.findByEmployeeManagerIdOrderByStartDateDesc(currentUser.employee(jwt).getId())
                .stream().map(this::to).toList();
    }

    @PutMapping("/{id}/approve")
    public LeaveResponse approve(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        requireManager(jwt);
        return to(service.approve(id, currentUser.employee(jwt)));
    }

    @PutMapping("/{id}/reject")
    public LeaveResponse reject(@PathVariable Long id, @RequestParam(required = false) String comment,
                                @AuthenticationPrincipal Jwt jwt) {
        requireManager(jwt);
        return to(service.reject(id, currentUser.employee(jwt), comment));
    }

    private void requireManager(Jwt jwt) {
        if (!currentUser.isManager(jwt)) throw new AccessDeniedException("Nur für Führungskräfte");
    }

    @PutMapping("/{id}/cancel")
    public LeaveResponse cancel(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        LeaveRequest r = requests.findById(id).orElseThrow();
        if (!r.getEmployee().getId().equals(currentUser.employee(jwt).getId()))
            throw new AccessDeniedException("Nur eigene Anträge können storniert werden");
        return to(service.cancel(id));
    }

    private LeaveResponse to(LeaveRequest r) {
        Employee e = r.getEmployee();
        String name = ((e.getFirstName() == null ? "" : e.getFirstName()) + " " + (e.getLastName() == null ? "" : e.getLastName())).trim();
        return new LeaveResponse(r.getId(), e.getId(), name, r.getStartDate(), r.getEndDate(), r.getLeaveDays(),
                r.getStatus(), r.getComment());
    }
}

