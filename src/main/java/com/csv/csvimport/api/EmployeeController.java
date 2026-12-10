package com.csv.csvimport.api;

import com.csv.csvimport.domain.*;
import com.csv.csvimport.repository.EmployeeRepository;
import com.csv.csvimport.security.CurrentUser;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Mitarbeiterverwaltung (nur ADMIN, ausschließlich Mitarbeiter der eigenen Abteilung). */
@RestController
@RequestMapping("/api/employees")
@PreAuthorize("hasRole('ADMIN')")
public class EmployeeController {
    private final EmployeeRepository repository;
    private final CurrentUser currentUser;

    public EmployeeController(EmployeeRepository repository, CurrentUser currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
    }

    public record EmployeeRequest(String personalNumber, String firstName, String lastName, String email,
                                  Long departmentId, LocalDate dateOfJoining, EmployeeStatus status, String language,
                                  String address, String phoneNumber, String jobTitle, LocalDate birthDate,
                                  BigDecimal salary) {}

    public record EmployeeResponse(Long id, String personalNumber, String firstName, String lastName, String email,
                                   EmployeeStatus status, String language, String address, String phoneNumber,
                                   String jobTitle, LocalDate birthDate, LocalDate dateOfJoining, BigDecimal salary,
                                   Long departmentId, String departmentName) {}

    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@RequestBody EmployeeRequest request, @AuthenticationPrincipal Jwt jwt) {
        if (repository.existsByPersonalNumber(request.personalNumber()) || (request.email() != null && repository.existsByEmailIgnoreCase(request.email())))
            throw new IllegalArgumentException("Personalnummer oder E-Mail existiert bereits");
        Employee employee = new Employee(nextId(), request.personalNumber());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setDateOfJoining(request.dateOfJoining());
        employee.setAddress(request.address());
        employee.setPhoneNumber(request.phoneNumber());
        employee.setJobTitle(request.jobTitle());
        employee.setBirthDate(request.birthDate());
        employee.setSalary(request.salary());
        if (request.status() != null) employee.setStatus(request.status());
        if (request.language() != null) employee.setLanguage(request.language());
        employee.setDepartmentEntity(currentUser.department(jwt));
        employee = repository.save(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(to(employee));
    }

    @GetMapping("/{id}")
    public EmployeeResponse get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return to(scoped(id, jwt));
    }

    @GetMapping
    public Page<EmployeeResponse> page(@RequestParam(required = false) String search,
                                       @RequestParam(required = false) EmployeeStatus status,
                                       @RequestParam(required = false) String language,
                                       Pageable pageable,
                                       @AuthenticationPrincipal Jwt jwt) {
        String normalizedSearch = search == null || search.isBlank() ? null : search.trim();
        String normalizedLanguage = language == null || language.isBlank() ? null : language.trim();
        Long departmentId = currentUser.department(jwt).getId();
        return repository.searchInDepartment(departmentId, normalizedSearch, status, normalizedLanguage, pageable)
                .map(this::to);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @RequestBody EmployeeRequest request, @AuthenticationPrincipal Jwt jwt) {
        Employee employee = scoped(id, jwt);
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setDateOfJoining(request.dateOfJoining());
        employee.setAddress(request.address());
        employee.setPhoneNumber(request.phoneNumber());
        employee.setJobTitle(request.jobTitle());
        employee.setBirthDate(request.birthDate());
        employee.setSalary(request.salary());
        if (request.status() != null) employee.setStatus(request.status());
        if (request.language() != null) employee.setLanguage(request.language());
        return to(repository.save(employee));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Employee employee = scoped(id, jwt);
        employee.setStatus(EmployeeStatus.INACTIVE);
        repository.save(employee);
        return ResponseEntity.noContent().build();
    }

    private Employee scoped(Long id, Jwt jwt) {
        Employee employee = repository.findById(id).orElseThrow();
        currentUser.requireSameDepartment(jwt, employee);
        return employee;
    }

    private EmployeeResponse to(Employee e) {
        return new EmployeeResponse(e.getId(), e.getPersonalNumber(), e.getFirstName(), e.getLastName(), e.getEmail(), e.getStatus(), e.getLanguage(), e.getAddress(), e.getPhoneNumber(), e.getJobTitle(), e.getBirthDate(), e.getDateOfJoining(), e.getSalaryDecimal(), e.getDepartmentEntity().getId(), e.getDepartmentEntity().getName());
    }

    private long nextId() {
        return repository.findAll(Sort.by("id")).stream().mapToLong(e -> e.getId() == null ? 0 : e.getId()).max().orElse(0) + 1;
    }
}
