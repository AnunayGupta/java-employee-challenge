package com.reliaquest.api.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

/**
 * Integration test for EmployeeApiClient using MockRestServiceServer.
 * This tests the HTTP interaction without mocking RestTemplate.
 *
 * NOTE: This is OPTIONAL - only write if you need to verify HTTP-level details.
 */
@RestClientTest(EmployeeApiClient.class)
class EmployeeApiClientIntegrationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        public RestTemplate restTemplate() {
            return new RestTemplate();
        }
    }

    @Autowired
    private EmployeeApiClient employeeApiClient;

    @Autowired
    private RestTemplate restTemplate;

    private MockRestServiceServer mockServer;

    private String baseUrl = "http://localhost:8112/api/v1/employee";

    @BeforeEach
    void setUp() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void getAllEmployees_ShouldMakeCorrectHttpCall() {
        // Arrange
        String responseJson =
                """
            {
                "data": [
                    {
                        "id": "1",
                        "employee_name": "John Doe",
                        "employee_salary": 100000,
                        "employee_age": 30,
                        "employee_title": "Engineer",
                        "employee_email": "john@company.com"
                    }
                ],
                "status": "Success"
            }
            """;

        mockServer
                .expect(requestTo(baseUrl))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        // Act
        List<Employee> employees = employeeApiClient.getAllEmployees();

        // Assert
        assertNotNull(employees);
        assertEquals(1, employees.size());
        assertEquals("John Doe", employees.get(0).getEmployeeName());
        mockServer.verify();
    }

    @Test
    void getEmployeeById_ShouldMakeCorrectHttpCall() {
        String responseJson =
                """
            {
                "data": {
                    "id": "123",
                    "employee_name": "Jane Smith",
                    "employee_salary": 120000,
                    "employee_age": 35,
                    "employee_title": "Senior Engineer",
                    "employee_email": "jane@company.com"
                },
                "status": "Success"
            }
            """;

        mockServer
                .expect(requestTo(baseUrl + "/123"))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        Employee employee = employeeApiClient.getEmployeeById("123");

        assertNotNull(employee);
        assertEquals("Jane Smith", employee.getEmployeeName());
        mockServer.verify();
    }

    @Test
    void createEmployee_ShouldSendCorrectPayload() {
        EmployeeInput input = EmployeeInput.builder()
                .name("Bob Johnson")
                .salary(90000)
                .age(28)
                .title("Developer")
                .build();

        String responseJson =
                """
            {
                "data": {
                    "id": "456",
                    "employee_name": "Bob Johnson",
                    "employee_salary": 90000,
                    "employee_age": 28,
                    "employee_title": "Developer",
                    "employee_email": "bob@company.com"
                },
                "status": "Success"
            }
            """;

        mockServer
                .expect(requestTo(baseUrl))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andExpect(jsonPath("$.name").value("Bob Johnson"))
                .andExpect(jsonPath("$.salary").value(90000))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        Employee employee = employeeApiClient.createEmployee(input);

        assertNotNull(employee);
        assertEquals("Bob Johnson", employee.getEmployeeName());
        mockServer.verify();
    }

    @Test
    void getAllEmployees_WhenServerReturns500_ShouldThrowException() {
        mockServer
                .expect(requestTo(baseUrl))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withServerError());

        assertThrows(Exception.class, () -> employeeApiClient.getAllEmployees());
        mockServer.verify();
    }

    @Test
    void getEmployeeById_WhenNotFound_ShouldThrowException() {
        mockServer
                .expect(requestTo(baseUrl + "/999"))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withStatus(org.springframework.http.HttpStatus.NOT_FOUND));

        assertThrows(Exception.class, () -> employeeApiClient.getEmployeeById("999"));
        mockServer.verify();
    }
}
