package com.reliaquest.api.service;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import java.util.List;

/**
 * Service interface for employee operations.
 */
public interface IEmployeeService {

    /**
     * Retrieves all employees.
     *
     * @return List of all employees
     */
    List<Employee> getAllEmployees();

    /**
     * Searches employees by name fragment.
     *
     * @param searchString The search string to match against employee names
     * @return List of employees matching the search criteria
     */
    List<Employee> searchEmployeesByName(String searchString);

    /**
     * Retrieves an employee by ID.
     *
     * @param id The employee ID
     * @return The employee with the specified ID
     */
    Employee getEmployeeById(String id);

    /**
     * Gets the highest salary among all employees.
     *
     * @return The highest salary value
     */
    Integer getHighestSalary();

    /**
     * Gets the names of the top 10 highest earning employees.
     *
     * @return List of employee names
     */
    List<String> getTopTenHighestEarningEmployeeNames();

    /**
     * Creates a new employee.
     *
     * @param employeeInput The employee data
     * @return The created employee
     */
    Employee createEmployee(EmployeeInput employeeInput);

    /**
     * Deletes an employee by ID.
     *
     * @param id The employee ID to delete
     * @return The name of the deleted employee
     */
    String deleteEmployeeById(String id);
}
