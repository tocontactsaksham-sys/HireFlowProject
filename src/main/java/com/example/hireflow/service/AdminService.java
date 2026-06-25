package com.example.hireflow.service;

import com.example.hireflow.dto.response.AdminStatsResponse;
import com.example.hireflow.model.enums.ApplicationStatus;
import com.example.hireflow.model.enums.Role;
import com.example.hireflow.repository.ApplicationRepository;
import com.example.hireflow.repository.CompanyRepository;
import com.example.hireflow.repository.JobPostRepository;
import com.example.hireflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository        userRepository;
    private final CompanyRepository     companyRepository;
    private final JobPostRepository     jobPostRepository;
    private final ApplicationRepository applicationRepository;

    public AdminStatsResponse getStats() {
        return AdminStatsResponse.builder()
                .totalUsers(userRepository.count())
                .totalRecruiters(userRepository.countByRole(Role.RECRUITER))
                .totalCandidates(userRepository.countByRole(Role.CANDIDATE))
                .totalCompanies(companyRepository.count())
                .totalJobs(jobPostRepository.count())
                .activeJobs(jobPostRepository.countByActiveTrue())
                .totalApplications(applicationRepository.count())
                .pendingApplications(applicationRepository.countByStatus(ApplicationStatus.PENDING))
                .acceptedApplications(applicationRepository.countByStatus(ApplicationStatus.ACCEPTED))
                .rejectedApplications(applicationRepository.countByStatus(ApplicationStatus.REJECTED))
                .build();
    }
}
