package com.example.hireflow.repository;

import com.example.hireflow.model.Application;
import com.example.hireflow.model.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // A candidate sees their own applications
    Page<Application> findByCandidateId(Long candidateId, Pageable pageable);

    // A recruiter sees applications for their job posts
    Page<Application> findByJobPostCompanyRecruiterId(Long recruiterId, Pageable pageable);

    // Prevent duplicate applications
    boolean existsByCandidateIdAndJobPostId(Long candidateId, Long jobPostId);

    long countByStatus(ApplicationStatus status);
}
