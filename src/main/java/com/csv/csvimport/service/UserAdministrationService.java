package com.csv.csvimport.service;

import com.csv.csvimport.domain.Department;
import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.domain.Role;
import com.csv.csvimport.domain.UserAccount;
import com.csv.csvimport.repository.EmployeeRepository;
import com.csv.csvimport.repository.RoleRepository;
import com.csv.csvimport.repository.UserAccountRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Anlegen und Verwalten von Benutzern inkl. zugehörigem Mitarbeiter. */
@Service
public class UserAdministrationService {
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final UserAccountRepository users;
    private final EmployeeRepository employees;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final VacationBalanceService vacation;

    public UserAdministrationService(UserAccountRepository users, EmployeeRepository employees, RoleRepository roles,
                                     PasswordEncoder encoder, VacationBalanceService vacation) {
        this.users = users;
        this.employees = employees;
        this.roles = roles;
        this.encoder = encoder;
        this.vacation = vacation;
    }

    @Transactional
    public UserAccount create(Department department, String username, String email, String password,
                              String firstName, String lastName, boolean admin, boolean manager, Employee supervisor) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username ist erforderlich");
        validatePassword(password);
        if (users.existsByUsernameIgnoreCase(username) || users.existsByEmailIgnoreCase(email))
            throw new IllegalArgumentException("Benutzer existiert bereits");

        long id = employees.findAll(Sort.by("id")).stream().mapToLong(Employee::getId).max().orElse(0) + 1;
        Employee employee = new Employee(id, "P-" + department.getId() + "-" + id);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setDepartmentEntity(department);
        employee.setDateOfJoining(java.time.LocalDate.now());
        if (supervisor != null) employee.setManager(supervisor);
        employee = employees.saveAndFlush(employee);

        UserAccount user = new UserAccount(username, email, encoder.encode(password));
        user.setEmployee(employee);
        user.addRole(role(ROLE_EMPLOYEE));
        if (admin) user.addRole(role(ROLE_ADMIN));
        if (manager) user.addRole(role(ROLE_MANAGER));
        user = users.save(user);
        vacation.ensureBalance(employee, java.time.LocalDate.now().getYear());
        return user;
    }

    @Transactional
    public UserAccount update(UserAccount user, String firstName, String lastName, String email,
                              Boolean admin, Boolean manager, Employee supervisor, Boolean enabled) {
        Employee employee = user.getEmployee();
        if (firstName != null) employee.setFirstName(firstName);
        if (lastName != null) employee.setLastName(lastName);
        if (email != null && !email.equalsIgnoreCase(user.getEmail())) {
            if (users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("E-Mail wird bereits verwendet");
            user.setEmail(email);
            employee.setEmail(email);
        }
        if (admin != null) {
            Role adminRole = role(ROLE_ADMIN);
            if (admin) user.addRole(adminRole); else user.removeRole(adminRole);
        }
        if (manager != null) {
            Role managerRole = role(ROLE_MANAGER);
            if (manager) user.addRole(managerRole); else user.removeRole(managerRole);
        }
        if (supervisor != null) employee.setManager(supervisor);
        if (enabled != null) user.setEnabled(enabled);
        employees.save(employee);
        return users.save(user);
    }

    @Transactional
    public void resetPassword(UserAccount user, String password) {
        validatePassword(password);
        user.changePasswordHash(encoder.encode(password));
        users.save(user);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8) throw new IllegalArgumentException("Passwort muss mindestens 8 Zeichen lang sein");
    }

    private Role role(String name) {
        return roles.findByName(name).orElseGet(() -> roles.save(new Role(name)));
    }
}

