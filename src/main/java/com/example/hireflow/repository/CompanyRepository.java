package com.example.hireflow.repository;

import com.example.hireflow.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    List<Company> findByRecruiterId(Long recruiterId);
    Optional<Company> findByIdAndRecruiterId(Long id, Long recruiterId);
}
