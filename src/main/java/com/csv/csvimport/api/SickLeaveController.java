package com.csv.csvimport.api;

import com.csv.csvimport.domain.*;
import com.csv.csvimport.repository.*;
import com.csv.csvimport.security.CurrentUser;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sick-leaves")
public class SickLeaveController {
    private final SickLeaveRepository repository;
    private final CurrentUser currentUser;

    public SickLeaveController(SickLeaveRepository repository, CurrentUser currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }

    public record SickRequest(LocalDate startDate, LocalDate endDate) {}

    public record SickResponse(Long id, Long employeeId, String employeeName, LocalDate startDate, LocalDate endDate,
                               SickLeaveStatus status, boolean certificateRequired) {}

    @PostMapping
    public ResponseEntity<SickResponse> create(@RequestBody SickRequest request, @AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentUser.employee(jwt);
        SickLeave sick = repository.save(new SickLeave(employee, request.startDate(), request.endDate()));
        return ResponseEntity.status(HttpStatus.CREATED).body(to(sick));
    }

    @GetMapping("/my")
    public List<SickResponse> my(@AuthenticationPrincipal Jwt jwt) {
        return repository.findByEmployeeIdOrderByStartDateDesc(currentUser.employee(jwt).getId()).stream().map(this::to).toList();
    }

    /** Krankmeldungen der direkten Mitarbeiter – nur für Führungskräfte. */
    @GetMapping("/team")
    public List<SickResponse> team(@AuthenticationPrincipal Jwt jwt) {
        if (!currentUser.isManager(jwt)) throw new AccessDeniedException("Nur für Führungskräfte");
        return repository.findByEmployeeManagerIdOrderByStartDateDesc(currentUser.employee(jwt).getId())
                .stream().map(this::to).toList();
    }

    @PutMapping("/{id}/cancel")
    public SickResponse cancel(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        SickLeave sick = repository.findById(id).orElseThrow();
        Employee me = currentUser.employee(jwt);
        boolean own = sick.getEmployee().getId().equals(me.getId());
        if (!own && !isManagerOf(jwt, me, sick)) throw new AccessDeniedException("Keine Berechtigung");
        sick.cancel();
        return to(repository.save(sick));
    }

    @PutMapping("/{id}/confirm")
    public SickResponse confirm(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean certificateRequired,
                                @AuthenticationPrincipal Jwt jwt) {
        SickLeave sick = repository.findById(id).orElseThrow();
        if (!isManagerOf(jwt, currentUser.employee(jwt), sick)) throw new AccessDeniedException("Nur für die direkte Führungskraft");
        sick.confirm(certificateRequired);
        return to(repository.save(sick));
    }

    private boolean isManagerOf(Jwt jwt, Employee me, SickLeave sick) {
        Employee manager = sick.getEmployee().getManager();
        return currentUser.isManager(jwt) && manager != null && manager.getId().equals(me.getId());
    }

    private SickResponse to(SickLeave s) {
        Employee e = s.getEmployee();
        String name = ((e.getFirstName() == null ? "" : e.getFirstName()) + " " + (e.getLastName() == null ? "" : e.getLastName())).trim();
        return new SickResponse(s.getId(), e.getId(), name, s.getStartDate(), s.getEndDate(), s.getStatus(), s.isCertificateRequired());
    }
}

