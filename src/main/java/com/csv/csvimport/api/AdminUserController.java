package com.csv.csvimport.api;

import com.csv.csvimport.domain.Department;
import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.domain.UserAccount;
import com.csv.csvimport.repository.UserAccountRepository;
import com.csv.csvimport.security.CurrentUser;
import com.csv.csvimport.service.UserAdministrationService;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Benutzerverwaltung: nur für Admins, ausschließlich für Benutzer der eigenen Abteilung. */
@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserAccountRepository users;
    private final UserAdministrationService service;
    private final CurrentUser currentUser;

    public AdminUserController(UserAccountRepository users, UserAdministrationService service, CurrentUser currentUser) {
        this.users = users;
        this.service = service;
        this.currentUser = currentUser;
    }

    public record CreateUserRequest(String username, String email, String password, String firstName,
                                    String lastName, boolean admin, boolean manager, Long managerId) {}

    public record UpdateUserRequest(String firstName, String lastName, String email, Boolean admin, Boolean manager,
                                    Long managerId, Boolean enabled) {}

    public record PasswordRequest(String password) {}

    public record UserResponse(Long id, Long employeeId, String username, String email, String firstName,
                               String lastName, boolean enabled, boolean admin, boolean manager, Long managerId,
                               String managerName, Instant lastLoginAt) {}

    @GetMapping
    public List<UserResponse> list(@AuthenticationPrincipal Jwt jwt) {
        Department department = currentUser.department(jwt);
        return users.findByDepartment(department.getId()).stream().map(this::to).toList();
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@RequestBody CreateUserRequest request, @AuthenticationPrincipal Jwt jwt) {
        Employee supervisor = supervisor(request.managerId(), jwt);
        UserAccount created = service.create(currentUser.department(jwt), request.username(), request.email(),
                request.password(), request.firstName(), request.lastName(), request.admin(), request.manager(), supervisor);
        return ResponseEntity.status(HttpStatus.CREATED).body(to(created));
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @RequestBody UpdateUserRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        UserAccount target = scoped(id, jwt);
        if (target.getEmployee().getId().equals(currentUser.employee(jwt).getId())
                && (Boolean.FALSE.equals(request.enabled()) || Boolean.FALSE.equals(request.admin())))
            throw new IllegalArgumentException("Eigenes Konto kann nicht deaktiviert oder herabgestuft werden");
        Employee supervisor = supervisor(request.managerId(), jwt);
        if (supervisor != null && supervisor.getId().equals(target.getEmployee().getId()))
            throw new IllegalArgumentException("Ein Mitarbeiter kann nicht sein eigener Vorgesetzter sein");
        return to(service.update(target, request.firstName(), request.lastName(), request.email(),
                request.admin(), request.manager(), supervisor, request.enabled()));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<Void> resetPassword(@PathVariable Long id, @RequestBody PasswordRequest request,
                                              @AuthenticationPrincipal Jwt jwt) {
        service.resetPassword(scoped(id, jwt), request.password());
        return ResponseEntity.noContent().build();
    }

    /** Vorgesetzter muss in derselben Abteilung arbeiten und die Rolle MANAGER besitzen. */
    private Employee supervisor(Long managerId, Jwt jwt) {
        if (managerId == null) return null;
        return users.findByDepartment(currentUser.department(jwt).getId()).stream()
                .filter(u -> u.getEmployee() != null && managerId.equals(u.getEmployee().getId()))
                .filter(u -> u.getRoles().stream().anyMatch(r -> "MANAGER".equals(r.getName())))
                .map(UserAccount::getEmployee).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Vorgesetzter muss Führungskraft der eigenen Abteilung sein"));
    }

    private UserAccount scoped(Long id, Jwt jwt) {
        UserAccount user = users.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Benutzer"));
        if (user.getEmployee() == null) throw new AccessDeniedException("Benutzer gehört zu keiner Abteilung");
        currentUser.requireSameDepartment(jwt, user.getEmployee());
        return user;
    }

    private UserResponse to(UserAccount u) {
        Employee e = u.getEmployee();
        boolean admin = u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getName()));
        boolean manager = u.getRoles().stream().anyMatch(r -> "MANAGER".equals(r.getName()));
        Employee boss = e == null ? null : e.getManager();
        String bossName = boss == null ? null : ((boss.getFirstName() == null ? "" : boss.getFirstName()) + " "
                + (boss.getLastName() == null ? "" : boss.getLastName())).trim();
        return new UserResponse(u.getId(), e == null ? null : e.getId(), u.getUsername(), u.getEmail(),
                e == null ? null : e.getFirstName(), e == null ? null : e.getLastName(),
                u.isEnabled(), admin, manager, boss == null ? null : boss.getId(), bossName, u.getLastLoginAt());
    }
}

