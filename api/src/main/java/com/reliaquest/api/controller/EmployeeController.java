package com.reliaquest.api.controller;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.service.IEmployeeService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for employee operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController<Employee, EmployeeInput> {

    private final IEmployeeService employeeService;
    private final Validator validator;

    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        log.info("Request received: GET all employees");

        try {
            List<Employee> employees = employeeService.getAllEmployees();
            return ResponseEntity.ok(employees);
        } catch (Exception ex) {
            log.error("Error fetching all employees", ex);
            throw ex;
        }
    }

    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String searchString) {
        log.info("Request received: GET employees by name search: {}", searchString);

        try {
            List<Employee> employees = employeeService.searchEmployeesByName(searchString);
            return ResponseEntity.ok(employees);
        } catch (Exception ex) {
            log.error("Error searching employees by name: {}", searchString, ex);
            throw ex;
        }
    }

    @Override
    public ResponseEntity<Employee> getEmployeeById(String id) {
        log.info("Request received: GET employee by id: {}", id);

        try {
            Employee employee = employeeService.getEmployeeById(id);
            return ResponseEntity.ok(employee);
        } catch (Exception ex) {
            log.error("Error fetching employee by id: {}", id, ex);
            throw ex;
        }
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.info("Request received: GET highest salary of employees");

        try {
            Integer highestSalary = employeeService.getHighestSalary();
            return ResponseEntity.ok(highestSalary);
        } catch (Exception ex) {
            log.error("Error calculating highest salary", ex);
            throw ex;
        }
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.info("Request received: GET top 10 highest earning employee names");

        try {
            List<String> topTenNames = employeeService.getTopTenHighestEarningEmployeeNames();
            return ResponseEntity.ok(topTenNames);
        } catch (Exception ex) {
            log.error("Error fetching top 10 highest earning employees", ex);
            throw ex;
        }
    }

    @Override
    public ResponseEntity<Employee> createEmployee(EmployeeInput employeeInput) {
        log.info("Request received: POST create employee: {}", employeeInput.getName());
        
        // Manual validation
        Set<ConstraintViolation<EmployeeInput>> violations = validator.validate(employeeInput);
        if (!violations.isEmpty()) {
            Map<String, String> validationErrors = violations.stream()
                    .collect(Collectors.toMap(
                            v -> v.getPropertyPath().toString(),
                            ConstraintViolation::getMessage,
                            (existing, replacement) -> existing + ", " + replacement
                    ));
            
            throw new jakarta.validation.ValidationException(
                "Validation failed: " + validationErrors.toString()
            );
        }
        
        Employee createdEmployee = employeeService.createEmployee(employeeInput);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        log.info("Request received: DELETE employee by id: {}", id);

        try {
            String employeeName = employeeService.deleteEmployeeById(id);
            return ResponseEntity.ok(employeeName);
        } catch (Exception ex) {
            log.error("Error deleting employee by id: {}", id, ex);
            throw ex;
        }
    }
}
