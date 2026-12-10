package com.csv.csvimport.integration;

import com.csv.csvimport.domain.Department;
import com.csv.csvimport.domain.Employee;
import com.csv.csvimport.repository.EmployeeRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeDailyProcessingService: fachliche Zusammenführung mehrerer externer Datenquellen")
class EmployeeDailyProcessingServiceTest {
    @Mock EmployeeRepository employeeRepository;
    @Mock HolidayApiClient holidayApi;
    @Mock LeaveApiClient leaveApi;
    @Mock WorkingTimeApiClient workingTimeApi;
    @Mock DepartmentApiClient departmentApi;

    private EmployeeDailyProcessingService service;
    private Employee employee;
    private final LocalDate date = LocalDate.of(2026, 11, 22);

    @BeforeEach
    void arrangeServiceAndEmployee() {
        service = new EmployeeDailyProcessingService(employeeRepository, holidayApi, leaveApi, workingTimeApi, departmentApi);
        employee = new Employee(100L, "P-100");
        employee.setDepartmentEntity(new Department(10L, "IT", "Engineering"));
    }

    @Nested
    @DisplayName("Wenn alle vier externen Datenquellen erfolgreich antworten")
    class SuccessfulExternalResponses {
        @Test
        @DisplayName("werden Mitarbeiter, Feiertag, Urlaub, Arbeitszeit und Department vollständig zusammengeführt")
        void mergesAllFourResponses() {
            when(employeeRepository.findByPersonalNumber("P-100")).thenReturn(Optional.of(employee));
            when(holidayApi.getHoliday(date)).thenReturn(new HolidayApiClient.HolidayDto("Buß- und Bettag", true));
            when(leaveApi.getLeave(100L, date)).thenReturn(new LeaveApiClient.LeaveDto("APPROVED"));
            when(workingTimeApi.getWorkingTime(100L, date)).thenReturn(new WorkingTimeApiClient.WorkingTimeDto(480));
            when(departmentApi.getDepartment(10L)).thenReturn(new DepartmentApiClient.DepartmentDto("IT"));

            EmployeeDailyProcessingService.DailyResult result = service.process("P-100", date);

            assertThat(result.employeeId()).isEqualTo(100L);
            assertThat(result.holiday().holiday()).isTrue();
            assertThat(result.leave().status()).isEqualTo("APPROVED");
            assertThat(result.workingTime().workedMinutes()).isEqualTo(480);
            assertThat(result.department().name()).isEqualTo("IT");
            assertThat(result.warnings()).isEmpty();
        }

        @Test
        @DisplayName("werden die Aufrufe in fachlich notwendiger Reihenfolge ausgeführt")
        void callsApisInRequiredOrder() {
            when(employeeRepository.findByPersonalNumber("P-100")).thenReturn(Optional.of(employee));
            when(holidayApi.getHoliday(date)).thenReturn(new HolidayApiClient.HolidayDto(null, false));
            when(leaveApi.getLeave(100L, date)).thenReturn(new LeaveApiClient.LeaveDto("NONE"));
            when(workingTimeApi.getWorkingTime(100L, date)).thenReturn(new WorkingTimeApiClient.WorkingTimeDto(420));
            when(departmentApi.getDepartment(10L)).thenReturn(new DepartmentApiClient.DepartmentDto("IT"));

            service.process("P-100", date);

            InOrder inOrder = inOrder(employeeRepository, holidayApi, leaveApi, workingTimeApi, departmentApi);
            inOrder.verify(employeeRepository).findByPersonalNumber("P-100");
            inOrder.verify(holidayApi).getHoliday(date);
            inOrder.verify(leaveApi).getLeave(100L, date);
            inOrder.verify(workingTimeApi).getWorkingTime(100L, date);
            inOrder.verify(departmentApi).getDepartment(10L);
        }
    }

    @Nested
    @DisplayName("Wenn externe Datenquellen teilweise ausfallen")
    class PartialExternalFailures {
        @Test
        @DisplayName("liefert ein Feiertagsfehler ein Teilresultat mit klarer Warnung")
        void handlesHolidayFailureAsPartialResult() {
            when(employeeRepository.findByPersonalNumber("P-100")).thenReturn(Optional.of(employee));
            when(holidayApi.getHoliday(date)).thenThrow(new ExternalApiException("Holiday unavailable", new RuntimeException("500")));
            when(leaveApi.getLeave(100L, date)).thenReturn(new LeaveApiClient.LeaveDto("APPROVED"));
            when(workingTimeApi.getWorkingTime(100L, date)).thenReturn(new WorkingTimeApiClient.WorkingTimeDto(480));
            when(departmentApi.getDepartment(10L)).thenReturn(new DepartmentApiClient.DepartmentDto("IT"));

            EmployeeDailyProcessingService.DailyResult result = service.process("P-100", date);

            assertThat(result.holiday()).isNull();
            assertThat(result.leave().status()).isEqualTo("APPROVED");
            assertThat(result.workingTime().workedMinutes()).isEqualTo(480);
            assertThat(result.warnings()).containsExactly("Feiertagsdaten nicht verfügbar");
        }

        @Test
        @DisplayName("werden mehrere API-Ausfälle gesammelt und stoppen nicht die übrigen Aufrufe")
        void collectsMultipleFailuresAndContinues() {
            when(employeeRepository.findByPersonalNumber("P-100")).thenReturn(Optional.of(employee));
            when(holidayApi.getHoliday(date)).thenThrow(new ExternalApiException("Holiday unavailable", new RuntimeException()));
            when(leaveApi.getLeave(100L, date)).thenThrow(new ExternalApiException("Leave unavailable", new RuntimeException()));
            when(workingTimeApi.getWorkingTime(100L, date)).thenReturn(new WorkingTimeApiClient.WorkingTimeDto(390));
            when(departmentApi.getDepartment(10L)).thenThrow(new ExternalApiException("Department unavailable", new RuntimeException()));

            EmployeeDailyProcessingService.DailyResult result = service.process("P-100", date);

            assertThat(result.warnings()).containsExactlyInAnyOrder(
                    "Feiertagsdaten nicht verfügbar",
                    "Urlaubsdaten nicht verfügbar",
                    "Abteilungsdaten nicht verfügbar");
            assertThat(result.workingTime().workedMinutes()).isEqualTo(390);
        }
    }

    @Nested
    @DisplayName("Wenn der zentrale Mitarbeiter nicht gefunden wird")
    class MissingEmployee {
        @Test
        @DisplayName("wird die Verarbeitung sofort abgebrochen und kein externer Client aufgerufen")
        void failsBeforeExternalCalls() {
            when(employeeRepository.findByPersonalNumber("UNKNOWN")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.process("UNKNOWN", date))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Mitarbeiter nicht gefunden");

            verifyNoInteractions(holidayApi, leaveApi, workingTimeApi, departmentApi);
        }
    }
}

