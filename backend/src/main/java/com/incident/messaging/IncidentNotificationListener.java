package com.incident.messaging;

import com.incident.domain.Employee;
import com.incident.domain.Incident;
import com.incident.domain.IncidentNotification;
import com.incident.repository.EmployeeRepository;
import com.incident.repository.IncidentNotificationRepository;
import com.incident.repository.IncidentRepository;
import java.util.List;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class IncidentNotificationListener {
    private final IncidentRepository incidents;
    private final EmployeeRepository employees;
    private final IncidentNotificationRepository notifications;

    public IncidentNotificationListener(IncidentRepository incidents, EmployeeRepository employees,
                                        IncidentNotificationRepository notifications) {
        this.incidents = incidents;
        this.employees = employees;
        this.notifications = notifications;
    }

    @Transactional
    public void receive(IncidentEvent event) {
        Incident incident = incidents.findById(event.incidentId()).orElse(null);
        if (incident == null) return;

        List<Employee> recipients = employees.findByDepartmentEntityId(event.departmentId());
        String title = "COMPLETED".equals(event.eventType())
                ? "Incident abgeschlossen"
                : "Neues Incident";
        String message = title + " - " + event.insuranceCompany() + " - " + event.accidentLocation();

        for (Employee recipient : recipients) {
            notifications.save(new IncidentNotification(recipient, incident, title, message));
        }
    }
}

