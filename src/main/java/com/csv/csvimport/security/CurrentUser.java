package com.csv.csvimport.security;

import com.csv.csvimport.domain.Department;
import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.repository.EmployeeRepository;
import java.util.Arrays;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** Ermittelt Mitarbeiter, Abteilung und Rolle des angemeldeten Benutzers aus dem JWT. */
@Component
public class CurrentUser {
    private final EmployeeRepository employees;

    public CurrentUser(EmployeeRepository employees) {
        this.employees = employees;
    }

    public Employee employee(Jwt jwt) {
        Object claim = jwt.getClaim("employeeId");
        if (claim == null) throw new AccessDeniedException("Kein Mitarbeiter dem Benutzer zugeordnet");
        return employees.findById(Long.valueOf(claim.toString()))
                .orElseThrow(() -> new AccessDeniedException("Mitarbeiter nicht gefunden"));
    }

    public Department department(Jwt jwt) {
        Department department = employee(jwt).getDepartmentEntity();
        if (department == null) throw new AccessDeniedException("Mitarbeiter ist keiner Abteilung zugeordnet");
        return department;
    }

    public boolean isAdmin(Jwt jwt) {
        String authorities = jwt.getClaimAsString("authorities");
        return authorities != null && Arrays.asList(authorities.split(" ")).contains("ROLE_ADMIN");
    }

    public boolean isManager(Jwt jwt) {
        String authorities = jwt.getClaimAsString("authorities");
        return authorities != null && Arrays.asList(authorities.split(" ")).contains("ROLE_MANAGER");
    }

    /** Stellt sicher, dass der Zielmitarbeiter zur selben Abteilung wie der Anfragende gehört. */
    public void requireSameDepartment(Jwt jwt, Employee target) {
        Department mine = department(jwt);
        if (target.getDepartmentEntity() == null || !mine.getId().equals(target.getDepartmentEntity().getId()))
            throw new AccessDeniedException("Zugriff nur innerhalb der eigenen Abteilung");
    }
}

