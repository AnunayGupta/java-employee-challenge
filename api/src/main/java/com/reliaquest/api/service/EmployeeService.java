package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service implementation for employee operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService implements IEmployeeService {

    private final EmployeeApiClient employeeApiClient;

    @Override
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees");
        List<Employee> employees = employeeApiClient.getAllEmployees();
        log.info("Retrieved {} employees", employees.size());
        return employees;
    }

    @Override
    public List<Employee> searchEmployeesByName(String searchString) {
        log.info("Searching employees with name containing: {}", searchString);

        List<Employee> allEmployees = employeeApiClient.getAllEmployees();

        List<Employee> matchingEmployees = allEmployees.stream()
                .filter(emp -> emp.getEmployeeName() != null
                        && emp.getEmployeeName().toLowerCase().contains(searchString.toLowerCase()))
                .collect(Collectors.toList());

        log.info("Found {} employees matching search criteria", matchingEmployees.size());
        return matchingEmployees;
    }

    @Override
    public Employee getEmployeeById(String id) {
        log.info("Fetching employee with id: {}", id);
        Employee employee = employeeApiClient.getEmployeeById(id);
        log.info("Retrieved employee: {}", employee.getEmployeeName());
        return employee;
    }

    @Override
    public Integer getHighestSalary() {
        log.info("Calculating highest salary");

        List<Employee> employees = employeeApiClient.getAllEmployees();

        Integer highestSalary = employees.stream()
                .map(Employee::getEmployeeSalary)
                .filter(salary -> salary != null)
                .max(Integer::compareTo)
                .orElse(0);

        log.info("Highest salary: {}", highestSalary);
        return highestSalary;
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employees");

        List<Employee> employees = employeeApiClient.getAllEmployees();

        List<String> topTenNames = employees.stream()
                .filter(emp -> emp.getEmployeeSalary() != null)
                .sorted(Comparator.comparing(Employee::getEmployeeSalary).reversed())
                .limit(10)
                .map(Employee::getEmployeeName)
                .collect(Collectors.toList());

        log.info("Retrieved {} top earning employee names", topTenNames.size());
        return topTenNames;
    }

    @Override
    public Employee createEmployee(EmployeeInput employeeInput) {
        log.info("Creating employee with name: {}", employeeInput.getName());
        Employee createdEmployee = employeeApiClient.createEmployee(employeeInput);
        log.info("Successfully created employee with id: {}", createdEmployee.getId());
        return createdEmployee;
    }

    @Override
    public String deleteEmployeeById(String id) {
        log.info("Deleting employee with id: {}", id);

        // First get the employee to retrieve the name
        Employee employee = employeeApiClient.getEmployeeById(id);
        String employeeName = employee.getEmployeeName();

        // Delete the employee
        employeeApiClient.deleteEmployee(employeeName);

        log.info("Successfully deleted employee: {}", employeeName);
        return employeeName;
    }
}
