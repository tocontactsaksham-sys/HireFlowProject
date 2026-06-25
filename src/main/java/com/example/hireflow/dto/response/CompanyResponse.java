package com.example.hireflow.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponse {
    private Long id;
    private String name;
    private String description;
    private String location;
    private String website;
    private Long recruiterId;
    private String recruiterName;
    private int jobCount;
    private LocalDateTime createdAt;
}
