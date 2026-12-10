package com.csv.csvimport.api;

import com.csv.csvimport.domain.*;
import com.csv.csvimport.repository.*;
import com.csv.csvimport.security.CurrentUser;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/time-records")
public class ZeitErfassungController {
    private final ZeitErfassungRepository repository;
    private final CurrentUser currentUser;

    public ZeitErfassungController(ZeitErfassungRepository repository, CurrentUser currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }

    public record TimeRequest(LocalDate workDate, LocalTime startTime, LocalTime endTime, int breakMinutes) {}

    public record ClockOutRequest(int breakMinutes) {}

    public record TimeResponse(Long id, Long employeeId, LocalDate workDate, LocalTime startTime, LocalTime endTime,
            int breakMinutes, int workedMinutes, TimeRecordStatus status) {}

    @PostMapping
    public ResponseEntity<TimeResponse> create(@RequestBody TimeRequest request, @AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentUser.employee(jwt);
        if (request.workDate() != null && repository.findByEmployeeIdAndWorkDate(employee.getId(), request.workDate()).isPresent())
            throw new IllegalStateException("Für diesen Tag existiert bereits ein Zeiteintrag");
        ZeitErfassung record = new ZeitErfassung(employee, request.workDate(), request.startTime(), request.endTime(),
                request.breakMinutes());
        return ResponseEntity.status(HttpStatus.CREATED).body(to(repository.save(record)));
    }

    @PostMapping("/clock-in")
    public ResponseEntity<TimeResponse> clockIn(@AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentUser.employee(jwt);
        LocalDate today = LocalDate.now();
        if (repository.findByEmployeeIdAndWorkDate(employee.getId(), today).isPresent())
            throw new IllegalStateException("Sie haben sich heute bereits angemeldet (Kommen)");
        ZeitErfassung record = ZeitErfassung.clockIn(employee, today, LocalTime.now().withSecond(0).withNano(0));
        return ResponseEntity.status(HttpStatus.CREATED).body(to(repository.save(record)));
    }

    @PostMapping("/clock-out")
    public TimeResponse clockOut(@RequestBody(required = false) ClockOutRequest request, @AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentUser.employee(jwt);
        ZeitErfassung record = repository.findByEmployeeIdAndWorkDate(employee.getId(), LocalDate.now())
                .orElseThrow(() -> new IllegalStateException("Sie haben sich heute noch nicht angemeldet (Kommen)"));
        if (record.getEndTime() != null) throw new IllegalStateException("Sie haben sich heute bereits abgemeldet (Gehen)");
        record.clockOut(LocalTime.now().withSecond(0).withNano(0), request == null ? 0 : request.breakMinutes());
        return to(repository.save(record));
    }

    @GetMapping("/today")
    public ResponseEntity<TimeResponse> today(@AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentUser.employee(jwt);
        return repository.findByEmployeeIdAndWorkDate(employee.getId(), LocalDate.now())
                .map(r -> ResponseEntity.ok(to(r)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping
    public List<TimeResponse> range(@RequestParam LocalDate from, @RequestParam LocalDate to,
            @AuthenticationPrincipal Jwt jwt) {
        Employee employee = currentUser.employee(jwt);
        return repository.findByEmployeeIdAndWorkDateBetween(employee.getId(), from, to).stream()
                .sorted(Comparator.comparing(ZeitErfassung::getWorkDate).reversed()).map(this::to).toList();
    }

    private TimeResponse to(ZeitErfassung z) {
        return new TimeResponse(z.getId(), z.getEmployee().getId(), z.getWorkDate(), z.getStartTime(), z.getEndTime(),
                z.getBreakMinutes(), z.getWorkedMinutes(), z.getStatus());
    }
}

