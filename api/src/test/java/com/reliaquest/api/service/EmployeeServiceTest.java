package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeApiClient employeeApiClient;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee1;
    private Employee employee2;
    private List<Employee> employees;

    @BeforeEach
    void setUp() {
        employee1 = Employee.builder()
                .id("1")
                .employeeName("John Doe")
                .employeeSalary(100000)
                .employeeAge(30)
                .employeeTitle("Software Engineer")
                .employeeEmail("john.doe@company.com")
                .build();

        employee2 = Employee.builder()
                .id("2")
                .employeeName("Jane Smith")
                .employeeSalary(120000)
                .employeeAge(35)
                .employeeTitle("Senior Software Engineer")
                .employeeEmail("jane.smith@company.com")
                .build();

        employees = Arrays.asList(employee1, employee2);
    }

    @Test
    void getAllEmployees_ShouldReturnAllEmployees() {
        when(employeeApiClient.getAllEmployees()).thenReturn(employees);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(employeeApiClient, times(1)).getAllEmployees();
    }

    @Test
    void searchEmployeesByName_ShouldReturnMatchingEmployees() {
        when(employeeApiClient.getAllEmployees()).thenReturn(employees);

        List<Employee> result = employeeService.searchEmployeesByName("John");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getEmployeeName());
    }

    @Test
    void searchEmployeesByName_ShouldBeCaseInsensitive() {
        when(employeeApiClient.getAllEmployees()).thenReturn(employees);

        List<Employee> result = employeeService.searchEmployeesByName("JANE");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getEmployeeName());
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee() {
        when(employeeApiClient.getEmployeeById("1")).thenReturn(employee1);

        Employee result = employeeService.getEmployeeById("1");

        assertNotNull(result);
        assertEquals("John Doe", result.getEmployeeName());
        verify(employeeApiClient, times(1)).getEmployeeById("1");
    }

    @Test
    void getHighestSalary_ShouldReturnHighestSalary() {
        when(employeeApiClient.getAllEmployees()).thenReturn(employees);

        Integer result = employeeService.getHighestSalary();

        assertNotNull(result);
        assertEquals(120000, result);
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnSortedNames() {
        when(employeeApiClient.getAllEmployees()).thenReturn(employees);

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Jane Smith", result.get(0));
        assertEquals("John Doe", result.get(1));
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() {
        EmployeeInput input = EmployeeInput.builder()
                .name("Bob Johnson")
                .salary(90000)
                .age(28)
                .title("Developer")
                .build();

        Employee createdEmployee = Employee.builder()
                .id("3")
                .employeeName("Bob Johnson")
                .employeeSalary(90000)
                .employeeAge(28)
                .employeeTitle("Developer")
                .build();

        when(employeeApiClient.createEmployee(any(EmployeeInput.class))).thenReturn(createdEmployee);

        Employee result = employeeService.createEmployee(input);

        assertNotNull(result);
        assertEquals("Bob Johnson", result.getEmployeeName());
        verify(employeeApiClient, times(1)).createEmployee(input);
    }

    @Test
    void deleteEmployeeById_ShouldReturnEmployeeName() {
        when(employeeApiClient.getEmployeeById("1")).thenReturn(employee1);
        doNothing().when(employeeApiClient).deleteEmployee(anyString());

        String result = employeeService.deleteEmployeeById("1");

        assertEquals("John Doe", result);
        verify(employeeApiClient, times(1)).getEmployeeById("1");
        verify(employeeApiClient, times(1)).deleteEmployee("John Doe");
    }
}
