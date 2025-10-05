package com.reliaquest.api.controller;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.service.IEmployeeService;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IEmployeeService employeeService;

    @Test
    void getAllEmployees_ShouldReturnListOfEmployees() throws Exception {
        Employee employee = Employee.builder()
                .id("1")
                .employeeName("John Doe")
                .employeeSalary(100000)
                .employeeAge(30)
                .build();

        when(employeeService.getAllEmployees()).thenReturn(Arrays.asList(employee));

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].employee_name", is("John Doe")))
                .andExpect(jsonPath("$[0].employee_salary", is(100000)));
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnMatchingEmployees() throws Exception {
        Employee employee = Employee.builder().id("1").employeeName("John Doe").build();

        when(employeeService.searchEmployeesByName(anyString())).thenReturn(Arrays.asList(employee));

        mockMvc.perform(get("/api/v1/employee/search/John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].employee_name", is("John Doe")));
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee() throws Exception {
        Employee employee = Employee.builder()
                .id("1")
                .employeeName("John Doe")
                .employeeSalary(100000)
                .build();

        when(employeeService.getEmployeeById("1")).thenReturn(employee);

        mockMvc.perform(get("/api/v1/employee/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("1")))
                .andExpect(jsonPath("$.employee_name", is("John Doe")));
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnInteger() throws Exception {
        when(employeeService.getHighestSalary()).thenReturn(150000);

        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().string("150000"));
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnListOfNames() throws Exception {
        List<String> names = Arrays.asList("Jane Doe", "John Smith");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(names);

        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0]", is("Jane Doe")));
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() throws Exception {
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

        when(employeeService.createEmployee(any(EmployeeInput.class))).thenReturn(createdEmployee);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employee_name", is("Bob Johnson")))
                .andExpect(jsonPath("$.employee_salary", is(90000)));
    }

    @Test
    void createEmployee_WithInvalidInput_ShouldReturnBadRequest() throws Exception {
        EmployeeInput input =
                EmployeeInput.builder().name("").salary(-1000).age(10).title("").build();

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteEmployeeById_ShouldReturnEmployeeName() throws Exception {
        when(employeeService.deleteEmployeeById("1")).thenReturn("John Doe");

        mockMvc.perform(delete("/api/v1/employee/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("John Doe"));
    }
}
