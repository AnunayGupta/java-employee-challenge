package com.reliaquest.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating employee requests.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeInput {

    @NotBlank(message = "Employee name is required")
    @JsonProperty("name")
    private String name;

    @NotNull(message = "Salary is required") @Min(value = 1, message = "Salary must be greater than zero")
    @JsonProperty("salary")
    private Integer salary;

    @NotNull(message = "Age is required") @Min(value = 16, message = "Age must be at least 16")
    @Max(value = 75, message = "Age must not exceed 75")
    @JsonProperty("age")
    private Integer age;

    @NotBlank(message = "Title is required")
    @JsonProperty("title")
    private String title;
}
