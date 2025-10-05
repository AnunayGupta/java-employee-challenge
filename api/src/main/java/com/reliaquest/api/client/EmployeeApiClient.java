package com.reliaquest.api.client;

import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client for interacting with the Employee API with retry mechanism for rate limiting.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmployeeApiClient {

    private final RestTemplate restTemplate;

    @Value("${employee.api.base-url:http://localhost:8112/api/v1/employee}")
    private String baseUrl;

    @Retryable(
        value = {HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class},
        maxAttempts = 5,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public List<Employee> getAllEmployees() {
        log.debug("Calling API: GET {}", baseUrl);
        
        ResponseEntity<ApiResponse<List<Employee>>> response = restTemplate.exchange(
            baseUrl,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<ApiResponse<List<Employee>>>() {}
        );
        
        return response.getBody().getData();
    }

    @Retryable(
        value = {HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class},
        maxAttempts = 5,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public Employee getEmployeeById(String id) {
        String url = baseUrl + "/" + id;
        log.debug("Calling API: GET {}", url);
        
        ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<ApiResponse<Employee>>() {}
        );
        
        return response.getBody().getData();
    }

    @Retryable(
        value = {HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class},
        maxAttempts = 5,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public Employee createEmployee(EmployeeInput employeeInput) {
        log.debug("Calling API: POST {}", baseUrl);
        
        ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
            baseUrl,
            HttpMethod.POST,
            new org.springframework.http.HttpEntity<>(employeeInput),
            new ParameterizedTypeReference<ApiResponse<Employee>>() {}
        );
        
        return response.getBody().getData();
    }

    @Retryable(
        value = {HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class},
        maxAttempts = 5,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public void deleteEmployee(String name) {
        log.debug("Calling API: DELETE {} with body: {}", baseUrl, name);
        
        // Create request body with employee name (as per actual Mock API implementation)
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", name);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);
        
        restTemplate.exchange(
            baseUrl,
            HttpMethod.DELETE,
            request,
            new ParameterizedTypeReference<ApiResponse<Boolean>>() {}
        );
    }
}