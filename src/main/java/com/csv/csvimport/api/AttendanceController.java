package com.csv.csvimport.api;

import com.csv.csvimport.domain.*;
import com.csv.csvimport.repository.*;
import com.csv.csvimport.security.CurrentUser;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Anwesenheitsübersicht der eigenen Abteilung. Urlaub/Krankheit sieht nur die direkte Führungskraft, alle anderen "abwesend". */
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    public enum PresenceStatus { NOT_ARRIVED, PRESENT, LEFT, VACATION, SICK, ABSENT }

    public record AttendanceRow(Long employeeId, String name, PresenceStatus status, LocalTime clockIn,
                                LocalTime clockOut, int workedMinutes) {}

    private final EmployeeRepository employees;
    private final ZeitErfassungRepository times;
    private final LeaveRequestRepository leaves;
    private final SickLeaveRepository sicks;
    private final CurrentUser currentUser;

    public AttendanceController(EmployeeRepository employees, ZeitErfassungRepository times, LeaveRequestRepository leaves,
                                SickLeaveRepository sicks, CurrentUser currentUser) {
        this.employees = employees;
        this.times = times;
        this.leaves = leaves;
        this.sicks = sicks;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<AttendanceRow> day(@RequestParam(required = false) LocalDate date, @AuthenticationPrincipal Jwt jwt) {
        LocalDate day = date == null ? LocalDate.now() : date;
        Long departmentId = currentUser.department(jwt).getId();
        boolean admin = currentUser.isAdmin(jwt);

        Map<Long, ZeitErfassung> records = times.findByEmployeeDepartmentEntityIdAndWorkDate(departmentId, day).stream()
                .collect(Collectors.toMap(z -> z.getEmployee().getId(), z -> z, (a, b) -> a));
        Set<Long> onVacation = leaves.findByEmployeeDepartmentEntityIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                departmentId, LeaveStatus.APPROVED, day, day).stream().map(l -> l.getEmployee().getId()).collect(Collectors.toSet());
        Set<Long> sick = sicks.findByEmployeeDepartmentEntityIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                departmentId, day, day).stream().filter(s -> s.getStatus() != SickLeaveStatus.CANCELLED)
                .map(s -> s.getEmployee().getId()).collect(Collectors.toSet());

        return employees.findByDepartmentEntityId(departmentId).stream()
                .filter(e -> e.getStatus() == EmployeeStatus.ACTIVE)
                .map(e -> row(e, records.get(e.getId()), onVacation.contains(e.getId()), sick.contains(e.getId()), admin))
                .sorted(Comparator.comparing(AttendanceRow::name))
                .toList();
    }

    private AttendanceRow row(Employee e, ZeitErfassung record, boolean vacation, boolean sick, boolean admin) {
        String name = ((e.getFirstName() == null ? "" : e.getFirstName()) + " " + (e.getLastName() == null ? "" : e.getLastName())).trim();
        PresenceStatus status;
        if (sick) status = admin ? PresenceStatus.SICK : PresenceStatus.ABSENT;
        else if (vacation) status = PresenceStatus.VACATION;
        else if (record == null) status = PresenceStatus.NOT_ARRIVED;
        else status = record.getEndTime() == null ? PresenceStatus.PRESENT : PresenceStatus.LEFT;
        return new AttendanceRow(e.getId(), name, status, record == null ? null : record.getStartTime(),
                record == null ? null : record.getEndTime(), record == null ? 0 : record.getWorkedMinutes());
    }
}

