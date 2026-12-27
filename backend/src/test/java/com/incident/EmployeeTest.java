package com.incident;

import com.incident.domain.Employee;
import com.incident.domain.EmployeeStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmployeeDomainTest {
 @Test void managerAssignmentAndSelfAssignment(){Employee manager=new Employee(1L,"M1");Employee employee=new Employee(2L,"E1");employee.setManager(manager);assertEquals(manager,employee.getManager());assertTrue(manager.getDirectReports().contains(employee));assertThrows(IllegalArgumentException.class,()->employee.setManager(employee));}
 @Test void hierarchyCycleIsRejected(){Employee a=new Employee(1L,"A");Employee b=new Employee(2L,"B");a.setManager(b);assertThrows(IllegalArgumentException.class,()->b.setManager(a));}
 @Test void negativeSalaryAndInvalidEmailAreRejected(){Employee employee=new Employee(1L,"E1");assertThrows(IllegalArgumentException.class,()->employee.setSalary(-1.0));assertThrows(IllegalArgumentException.class,()->employee.setEmail("invalid"));employee.setStatus(EmployeeStatus.INACTIVE);assertEquals(EmployeeStatus.INACTIVE,employee.getStatus());}
 @Test void employeeLanguageIsStoredAndTrimmed(){Employee employee=new Employee(1L,"E1");employee.setLanguage(" 444, Französisch ");assertEquals("444, Französisch",employee.getLanguage());employee.setLanguage(" ");assertNull(employee.getLanguage());}
}
