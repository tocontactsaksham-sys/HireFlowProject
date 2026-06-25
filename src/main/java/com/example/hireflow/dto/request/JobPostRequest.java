package com.example.hireflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class JobPostRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    private String description;
    private String location;

    @Positive(message = "Minimum salary must be positive")
    private Double minSalary;

    @Positive(message = "Maximum salary must be positive")
    private Double maxSalary;

    @NotNull(message = "Company ID is required")
    private Long companyId;
}
