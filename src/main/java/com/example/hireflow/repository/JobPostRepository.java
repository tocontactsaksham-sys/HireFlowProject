package com.example.hireflow.repository;

import com.example.hireflow.model.JobPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobPostRepository extends JpaRepository<JobPost, Long>,
                                           JpaSpecificationExecutor<JobPost> {

    List<JobPost> findByCompanyId(Long companyId);
    Optional<JobPost> findByIdAndCompanyRecruiterId(Long id, Long recruiterId);
    long countByActiveTrue();
}
