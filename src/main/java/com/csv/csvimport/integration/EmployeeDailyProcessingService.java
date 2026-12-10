package com.csv.csvimport.integration;

import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.repository.EmployeeRepository;
import feign.FeignException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EmployeeDailyProcessingService {
    private final EmployeeRepository employees;
    private final HolidayApiClient holidays;
    private final LeaveApiClient leaveApi;
    private final WorkingTimeApiClient workingTimeApi;
    private final DepartmentApiClient departmentApi;

    public EmployeeDailyProcessingService(EmployeeRepository employees,
                                          HolidayApiClient holidays,
                                          LeaveApiClient leaveApi,
                                          WorkingTimeApiClient workingTimeApi,
                                          DepartmentApiClient departmentApi) {
        this.employees = employees;
        this.holidays = holidays;
        this.leaveApi = leaveApi;
        this.workingTimeApi = workingTimeApi;
        this.departmentApi = departmentApi;
    }

    public DailyResult process(String personalNumber, LocalDate date) {
        Employee employee = employees.findByPersonalNumber(personalNumber)
                .orElseThrow(() -> new IllegalArgumentException("Mitarbeiter nicht gefunden: " + personalNumber));

        List<String> warnings = new ArrayList<>();
        HolidayApiClient.HolidayDto holiday = optionalHoliday(date, warnings);
        LeaveApiClient.LeaveDto leave = optionalLeave(employee.getId(), date, warnings);
        WorkingTimeApiClient.WorkingTimeDto workingTime = optionalWorkingTime(employee.getId(), date, warnings);
        DepartmentApiClient.DepartmentDto department = employee.getDepartmentEntity() == null
                ? null
                : optionalDepartment(employee.getDepartmentEntity().getId(), warnings);

        return new DailyResult(employee.getId(), personalNumber, date, holiday, leave, workingTime, department, List.copyOf(warnings));
    }

    private HolidayApiClient.HolidayDto optionalHoliday(LocalDate date, List<String> warnings) {
        try { return holidays.getHoliday(date); }
        catch (ExternalApiException e) { warnings.add("Feiertagsdaten nicht verfügbar"); return null; }
        catch (FeignException e) { warnings.add("Feiertagsdaten nicht verfügbar"); return null; }
    }

    private LeaveApiClient.LeaveDto optionalLeave(Long employeeId, LocalDate date, List<String> warnings) {
        try { return leaveApi.getLeave(employeeId, date); }
        catch (ExternalApiException e) { warnings.add("Urlaubsdaten nicht verfügbar"); return null; }
        catch (FeignException e) { warnings.add("Urlaubsdaten nicht verfügbar"); return null; }
    }

    private WorkingTimeApiClient.WorkingTimeDto optionalWorkingTime(Long employeeId, LocalDate date, List<String> warnings) {
        try { return workingTimeApi.getWorkingTime(employeeId, date); }
        catch (ExternalApiException e) { warnings.add("Arbeitszeitdaten nicht verfügbar"); return null; }
        catch (FeignException e) { warnings.add("Arbeitszeitdaten nicht verfügbar"); return null; }
    }

    private DepartmentApiClient.DepartmentDto optionalDepartment(Long departmentId, List<String> warnings) {
        try { return departmentApi.getDepartment(departmentId); }
        catch (ExternalApiException e) { warnings.add("Abteilungsdaten nicht verfügbar"); return null; }
        catch (FeignException e) { warnings.add("Abteilungsdaten nicht verfügbar"); return null; }
    }

    public record DailyResult(Long employeeId, String personalNumber, LocalDate date,
                              HolidayApiClient.HolidayDto holiday,
                              LeaveApiClient.LeaveDto leave,
                              WorkingTimeApiClient.WorkingTimeDto workingTime,
                              DepartmentApiClient.DepartmentDto department,
                              List<String> warnings) { }
}
