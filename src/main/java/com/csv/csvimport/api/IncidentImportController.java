package com.csv.csvimport.api;

import com.csv.csvimport.domain.Department;
import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.domain.Incident;
import com.csv.csvimport.repository.EmployeeRepository;
import com.csv.csvimport.repository.IncidentRepository;
import com.csv.csvimport.security.CurrentUser;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** CSV-Import von Incidents in die Abteilung des angemeldeten Administrators. */
@RestController
@RequestMapping("/api/incidents/import")
@PreAuthorize("hasRole('ADMIN')")
public class IncidentImportController {
    public static final List<String> HEADERS = List.of("insuranceCompany", "insuranceNumber", "claimNumber",
            "accidentDate", "accidentLocation", "damagedDescription", "vehicleRegistration", "vehicleManufacturer",
            "vehicleModel", "description", "assignedToEmail");
    private static final List<String> REQUIRED = List.of("insuranceCompany", "accidentDate", "accidentLocation", "damagedDescription");
    private static final int MAX_ROWS = 2000;
    private static final CSVFormat FORMAT = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true)
            .setIgnoreEmptyLines(true).setTrim(true).get();

    public record RowError(long row, String message) {}

    public record ImportResult(int total, int imported, List<RowError> errors) {}

    private final IncidentRepository incidents;
    private final EmployeeRepository employees;
    private final CurrentUser currentUser;

    public IncidentImportController(IncidentRepository incidents, EmployeeRepository employees, CurrentUser currentUser) {
        this.incidents = incidents;
        this.employees = employees;
        this.currentUser = currentUser;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult importCsv(@RequestParam("file") MultipartFile file, @AuthenticationPrincipal Jwt jwt) throws IOException {
        Employee me = currentUser.employee(jwt);
        Department department = currentUser.department(jwt);
        String content = new String(stripBom(file.getBytes()), StandardCharsets.UTF_8);

        Map<String, Employee> byEmail = employees.findByDepartmentEntityId(department.getId()).stream()
                .filter(e -> e.getEmail() != null)
                .collect(Collectors.toMap(e -> e.getEmail().toLowerCase(), Function.identity(), (a, b) -> a));

        List<RowError> errors = new ArrayList<>();
        int total = 0;
        int imported = 0;
        try (CSVParser parser = FORMAT.parse(new StringReader(content))) {
            List<String> headers = parser.getHeaderNames();
            if (!headers.containsAll(REQUIRED) || !HEADERS.containsAll(headers))
                throw new IllegalArgumentException("Ungültige CSV-Spalten. Erwartet: " + String.join(", ", HEADERS)
                        + " (Pflicht: " + String.join(", ", REQUIRED) + ")");
            for (CSVRecord record : parser) {
                if (++total > MAX_ROWS) throw new IllegalArgumentException("Maximal " + MAX_ROWS + " Zeilen pro Datei");
                try {
                    Incident incident = new Incident(department, me, value(record, "insuranceCompany"),
                            value(record, "insuranceNumber"), value(record, "claimNumber"), date(record),
                            value(record, "accidentLocation"), value(record, "damagedDescription"),
                            value(record, "vehicleRegistration"), value(record, "vehicleManufacturer"),
                            value(record, "vehicleModel"), value(record, "description"));
                    String email = value(record, "assignedToEmail");
                    if (email != null) {
                        Employee assignee = byEmail.get(email.toLowerCase());
                        if (assignee == null) throw new IllegalArgumentException("Bearbeiter '" + email + "' nicht in Ihrer Abteilung gefunden");
                        incident.assign(assignee);
                    }
                    incidents.save(incident);
                    imported++;
                } catch (RuntimeException e) {
                    errors.add(new RowError(record.getRecordNumber() + 1, e.getMessage()));
                }
            }
        }
        if (total == 0) throw new IllegalArgumentException("CSV-Datei ist leer");
        return new ImportResult(total, imported, errors);
    }

    private static String value(CSVRecord record, String column) {
        if (!record.isMapped(column) || !record.isSet(column)) return null;
        String v = record.get(column);
        return v == null || v.isBlank() ? null : v;
    }

    private static LocalDate date(CSVRecord record) {
        String v = value(record, "accidentDate");
        if (v == null) return null;
        try {
            return LocalDate.parse(v);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Unfalldatum muss im Format JJJJ-MM-TT angegeben werden (z. B. 2026-11-30)");
        }
    }

    private static byte[] stripBom(byte[] bytes) {
        return bytes.length >= 3 && (bytes[0] & 255) == 239 && (bytes[1] & 255) == 187 && (bytes[2] & 255) == 191
                ? Arrays.copyOfRange(bytes, 3, bytes.length) : bytes;
    }
}

