package com.csv.csvimport.api;

import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.domain.IncidentNotification;
import com.csv.csvimport.repository.EmployeeRepository;
import com.csv.csvimport.repository.IncidentNotificationRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class IncidentNotificationController {
    private final IncidentNotificationRepository notifications;
    private final EmployeeRepository employees;

    public IncidentNotificationController(IncidentNotificationRepository notifications, EmployeeRepository employees) {
        this.notifications = notifications;
        this.employees = employees;
    }

    public record NotificationResponse(Long id, Long incidentId, String title, String message,
                                       Instant createdAt, Instant readAt) {}

    @GetMapping
    public List<NotificationResponse> list(@AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentEmployee(jwt);
        return notifications.findByRecipientIdOrderByCreatedAtDesc(employee.getId())
                .stream().map(this::to).toList();
    }

    @GetMapping("/unread-count")
    public long unreadCount(@AuthenticationPrincipal Jwt jwt) {
        return notifications.countByRecipientIdAndReadAtIsNull(currentEmployee(jwt).getId());
    }

    @PostMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentEmployee(jwt);
        IncidentNotification notification = notifications.findByIdAndRecipientId(id, employee.getId())
                .orElseThrow(() -> new AccessDeniedException("Benachrichtigung gehört nicht zu Ihnen"));
        notification.markRead();
        return to(notifications.save(notification));
    }

    @PostMapping("/read-all")
    public void markAllRead(@AuthenticationPrincipal Jwt jwt) {
        Long employeeId = currentEmployee(jwt).getId();
        List<IncidentNotification> unread = notifications.findByRecipientIdOrderByCreatedAtDesc(employeeId);
        for (IncidentNotification notification : unread) notification.markRead();
        notifications.saveAll(unread);
    }

    private Employee currentEmployee(Jwt jwt) {
        Object claim = jwt.getClaim("employeeId");
        if (claim == null) throw new AccessDeniedException("Kein Mitarbeiter dem Benutzer zugeordnet");
        return employees.findById(Long.valueOf(claim.toString())).orElseThrow();
    }

    private NotificationResponse to(IncidentNotification n) {
        return new NotificationResponse(n.getId(), n.getIncident().getId(), n.getTitle(), n.getMessage(),
                n.getCreatedAt(), n.getReadAt());
    }
}
