package com.reliaquest.api;

import static org.junit.jupiter.api.Assertions.*;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import java.util.List;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

/**
 * End-to-End Test - Tests the entire application stack.
 * Requires the Mock Employee API server to be running on port 8112.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("e2e")
class EmployeeApiEndToEndTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getAllEmployees_ShouldReturnEmployeesFromRealAPI() {
        ResponseEntity<List<Employee>> response = restTemplate.exchange(
                "/api/v1/employee", HttpMethod.GET, null, new ParameterizedTypeReference<List<Employee>>() {});

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().size() > 0);
    }

    @Test
    void createAndDeleteEmployee_ShouldWorkEndToEnd() {
        // Create employee
        EmployeeInput input = EmployeeInput.builder()
                .name("Integration Test User")
                .salary(75000)
                .age(30)
                .title("QA Engineer")
                .build();

        ResponseEntity<Employee> createResponse = restTemplate.postForEntity("/api/v1/employee", input, Employee.class);

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());
        String employeeId = createResponse.getBody().getId();

        // Verify employee exists
        ResponseEntity<Employee> getResponse =
                restTemplate.getForEntity("/api/v1/employee/" + employeeId, Employee.class);

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals("Integration Test User", getResponse.getBody().getEmployeeName());

        // Delete employee
        restTemplate.delete("/api/v1/employee/" + employeeId);

        // Verify deletion (should return 404)
        ResponseEntity<Employee> verifyResponse =
                restTemplate.getForEntity("/api/v1/employee/" + employeeId, Employee.class);

        assertEquals(HttpStatus.NOT_FOUND, verifyResponse.getStatusCode());
    }

    @Test
    void searchEmployees_ShouldReturnMatchingResults() {
        ResponseEntity<List<Employee>> response = restTemplate.exchange(
                "/api/v1/employee/search/engineer",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Employee>>() {});

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        // Verify all results contain "engineer" (case-insensitive)
        response.getBody()
                .forEach(emp -> assertTrue(emp.getEmployeeName().toLowerCase().contains("engineer")
                        || emp.getEmployeeTitle().toLowerCase().contains("engineer")));
    }

    @Test
    void getHighestSalary_ShouldReturnActualHighestSalary() {
        ResponseEntity<Integer> response = restTemplate.getForEntity("/api/v1/employee/highestSalary", Integer.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() > 0);
    }

    @Test
    void createEmployee_WithInvalidData_ShouldReturn400() {
        EmployeeInput invalidInput = EmployeeInput.builder()
                .name("") // Invalid - blank
                .salary(-1000) // Invalid - negative
                .age(10) // Invalid - under 16
                .title("") // Invalid - blank
                .build();

        ResponseEntity<String> response = restTemplate.postForEntity("/api/v1/employee", invalidInput, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
