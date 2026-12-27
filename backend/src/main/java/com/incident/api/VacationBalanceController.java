package com.incident.api;

import com.incident.domain.Employee;
import com.incident.repository.EmployeeVacationBalanceRepository;
import com.incident.security.CurrentUser;
import com.incident.service.VacationBalanceService;
import java.math.BigDecimal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vacation-balances")
public class VacationBalanceController {
    private final EmployeeVacationBalanceRepository balances;
    private final VacationBalanceService service;
    private final com.incident.repository.EmployeeRepository employees;
    private final CurrentUser currentUser;

    public VacationBalanceController(EmployeeVacationBalanceRepository balances, VacationBalanceService service,
                                     com.incident.repository.EmployeeRepository employees, CurrentUser currentUser) {
        this.balances = balances;
        this.service = service;
        this.employees = employees;
        this.currentUser = currentUser;
    }

    public record BalanceResponse(Long employeeId, int year, BigDecimal annualEntitlement, BigDecimal carriedOverDays,
                                  BigDecimal usedDays, BigDecimal reservedDays, BigDecimal availableDays) {}

    @GetMapping("/my")
    public BalanceResponse my(@RequestParam int year, @AuthenticationPrincipal Jwt jwt) {
        Employee me = currentUser.employee(jwt);
        return to(me.getId(), year, service.ensureBalance(me, year));
    }

    @GetMapping("/{employeeId}")
    public BalanceResponse get(@PathVariable Long employeeId, @RequestParam int year, @AuthenticationPrincipal Jwt jwt) {
        Employee me = currentUser.employee(jwt);
        if (!me.getId().equals(employeeId)) {
            if (!currentUser.isAdmin(jwt)) throw new AccessDeniedException("Keine Berechtigung");
            Employee target = employees.findById(employeeId).orElseThrow();
            currentUser.requireSameDepartment(jwt, target);
        }
        var b = balances.findByEmployeeIdAndVacationYear(employeeId, year).orElseThrow();
        return to(employeeId, year, b);
    }

    private BalanceResponse to(Long employeeId, int year, com.incident.domain.EmployeeVacationBalance b) {
        return new BalanceResponse(employeeId, year, b.getAnnualEntitlement(), b.getCarriedOverDays(), b.getUsedDays(),
                b.getReservedDays(), b.availableDays());
    }
}

