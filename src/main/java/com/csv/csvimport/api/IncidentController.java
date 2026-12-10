package com.csv.csvimport.api;

import com.csv.csvimport.domain.*;
import com.csv.csvimport.messaging.IncidentEvent;
import com.csv.csvimport.messaging.QueueRegistry;
import com.csv.csvimport.messaging.RabbitIncidentConfig;
import com.csv.csvimport.repository.EmployeeRepository;
import com.csv.csvimport.repository.IncidentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {
    private final IncidentRepository incidents;
    private final EmployeeRepository employees;
    private final RabbitTemplate rabbit;

    public IncidentController(IncidentRepository incidents, EmployeeRepository employees, RabbitTemplate rabbit) {
        this.incidents = incidents;
        this.employees = employees;
        this.rabbit = rabbit;
    }

    public record IncidentRequest(
            String insuranceCompany, String insuranceNumber, String claimNumber,
            LocalDate accidentDate, String accidentLocation, String damagedDescription,
            String vehicleRegistration, String vehicleManufacturer, String vehicleModel,
            String description, Long assignedToId
    ) {}

    public record IncidentResponse(
            Long id, Long departmentId, String departmentName, Long reportedById,
            Long assignedToId, String insuranceCompany, String insuranceNumber, String claimNumber,
            LocalDate accidentDate, String accidentLocation, String damagedDescription,
            String vehicleRegistration, String vehicleManufacturer, String vehicleModel,
            String description, IncidentStatus status, java.time.Instant createdAt,
            java.time.Instant completedAt
    ) {}

    @PostMapping
    public ResponseEntity<IncidentResponse> create(@RequestBody IncidentRequest request,
                                                   @AuthenticationPrincipal Jwt jwt) {
        Employee current = currentEmployee(jwt);
        Department department = requireDepartment(current);
        Incident incident = incidents.save(new Incident(department, current,
                request.insuranceCompany(), request.insuranceNumber(), request.claimNumber(),
                request.accidentDate(), request.accidentLocation(), request.damagedDescription(),
                request.vehicleRegistration(), request.vehicleManufacturer(), request.vehicleModel(),
                request.description()));

        publish("CREATED", incident);
        return ResponseEntity.status(HttpStatus.CREATED).body(to(incident));
    }

    @GetMapping
    public List<IncidentResponse> list(@RequestParam(required = false) String q,
                                       @RequestParam(required = false) IncidentStatus status,
                                       @RequestParam(required = false) Long assignedToId,
                                       @AuthenticationPrincipal Jwt jwt) {
        Department department = requireDepartment(currentEmployee(jwt));
        String needle = q == null || q.isBlank() ? null : q.trim().toLowerCase();
        return incidents.findByDepartmentIdOrderByCreatedAtDesc(department.getId()).stream()
                .filter(i -> status == null || i.getStatus() == status)
                .filter(i -> assignedToId == null || (i.getAssignedTo() != null && assignedToId.equals(i.getAssignedTo().getId())))
                .filter(i -> needle == null || matches(i, needle))
                .map(this::to).toList();
    }

    @PutMapping("/{id}")
    public IncidentResponse update(@PathVariable Long id, @RequestBody IncidentRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        Department department = requireDepartment(currentEmployee(jwt));
        Incident incident = incidents.findByIdAndDepartmentId(id, department.getId())
                .orElseThrow(() -> new AccessDeniedException("Incident gehört nicht zu Ihrer Abteilung"));
        incident.update(request.insuranceCompany(), request.insuranceNumber(), request.claimNumber(),
                request.accidentDate(), request.accidentLocation(), request.damagedDescription(),
                request.vehicleRegistration(), request.vehicleManufacturer(), request.vehicleModel(),
                request.description());
        if (request.assignedToId() != null) {
            Employee employee = employees.findById(request.assignedToId())
                    .orElseThrow(() -> new java.util.NoSuchElementException("Mitarbeiter nicht gefunden"));
            incident.assign(employee);
        }
        return to(incidents.save(incident));
    }

    private boolean matches(Incident i, String needle) {
        return java.util.stream.Stream.of(i.getInsuranceCompany(), i.getInsuranceNumber(), i.getClaimNumber(),
                        i.getAccidentLocation(), i.getDamagedDescription(), i.getVehicleRegistration(),
                        i.getVehicleManufacturer(), i.getVehicleModel(), i.getDescription(), String.valueOf(i.getId()))
                .anyMatch(v -> v != null && v.toLowerCase().contains(needle));
    }

    public record ColleagueResponse(Long id, String name) {}

    @GetMapping("/colleagues")
    public List<ColleagueResponse> colleagues(@AuthenticationPrincipal Jwt jwt) {
        Department department = requireDepartment(currentEmployee(jwt));
        return employees.findByDepartmentEntityId(department.getId()).stream()
                .filter(e -> e.getStatus() == EmployeeStatus.ACTIVE)
                .map(e -> new ColleagueResponse(e.getId(),
                        ((e.getFirstName() == null ? "" : e.getFirstName()) + " " + (e.getLastName() == null ? "" : e.getLastName())).trim()))
                .sorted(java.util.Comparator.comparing(ColleagueResponse::name))
                .toList();
    }

    @PostMapping("/{id}/cancel")
    public IncidentResponse cancel(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Department department = requireDepartment(currentEmployee(jwt));
        Incident incident = incidents.findByIdAndDepartmentId(id, department.getId())
                .orElseThrow(() -> new AccessDeniedException("Incident gehört nicht zu Ihrer Abteilung"));
        incident.cancel();
        return to(incidents.save(incident));
    }

    @GetMapping("/{id}")
    public IncidentResponse get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Department department = requireDepartment(currentEmployee(jwt));
        return to(incidents.findByIdAndDepartmentId(id, department.getId())
                .orElseThrow(() -> new AccessDeniedException("Incident gehört nicht zu Ihrer Abteilung")));
    }

    @PostMapping("/{id}/complete")
    public IncidentResponse complete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Employee current = currentEmployee(jwt);
        Department department = requireDepartment(current);
        Incident incident = incidents.findByIdAndDepartmentId(id, department.getId())
                .orElseThrow(() -> new AccessDeniedException("Incident gehört nicht zu Ihrer Abteilung"));
        incident.complete(current);
        incident = incidents.save(incident);
        publish("COMPLETED", incident);
        return to(incident);
    }

    @PostMapping("/{id}/assign/{employeeId}")
    public IncidentResponse assign(@PathVariable Long id, @PathVariable Long employeeId,
                                   @AuthenticationPrincipal Jwt jwt) {
        Employee current = currentEmployee(jwt);
        Department department = requireDepartment(current);
        Incident incident = incidents.findByIdAndDepartmentId(id, department.getId())
                .orElseThrow(() -> new AccessDeniedException("Incident gehört nicht zu Ihrer Abteilung"));
        Employee employee = employees.findById(employeeId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Mitarbeiter nicht gefunden"));
        if (employee.getDepartmentEntity() == null || !employee.getDepartmentEntity().getId().equals(department.getId()))
            throw new AccessDeniedException("Mitarbeiter gehört nicht zu dieser Abteilung");
        incident.assign(employee);
        return to(incidents.save(incident));
    }

    private void publish(String eventType, Incident incident) {
        rabbit.convertAndSend(RabbitIncidentConfig.EXCHANGE,
                RabbitIncidentConfig.routingKey(incident.getDepartment().getId()),
                new IncidentEvent(eventType, incident.getId(), incident.getDepartment().getId(),
                        incident.getInsuranceCompany(), incident.getAccidentLocation()));
    }

    private Employee currentEmployee(Jwt jwt) {
        Object claim = jwt.getClaim("employeeId");
        if (claim == null) throw new AccessDeniedException("Kein Mitarbeiter dem Benutzer zugeordnet");
        return employees.findById(Long.valueOf(claim.toString())).orElseThrow();
    }

    private Department requireDepartment(Employee employee) {
        Department department = employee.getDepartmentEntity();
        if (department == null) throw new AccessDeniedException("Mitarbeiter ist keiner Abteilung zugeordnet");
        return department;
    }

    private IncidentResponse to(Incident i) {
        return new IncidentResponse(i.getId(), i.getDepartment().getId(), i.getDepartment().getName(),
                i.getReportedBy().getId(), i.getAssignedTo() == null ? null : i.getAssignedTo().getId(),
                i.getInsuranceCompany(), i.getInsuranceNumber(), i.getClaimNumber(), i.getAccidentDate(),
                i.getAccidentLocation(), i.getDamagedDescription(), i.getVehicleRegistration(),
                i.getVehicleManufacturer(), i.getVehicleModel(), i.getDescription(), i.getStatus(),
                i.getCreatedAt(), i.getCompletedAt());
    }
}

