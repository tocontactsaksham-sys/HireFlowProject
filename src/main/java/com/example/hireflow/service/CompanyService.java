package com.example.hireflow.service;

import com.example.hireflow.dto.request.CompanyRequest;
import com.example.hireflow.dto.response.CompanyResponse;
import com.example.hireflow.exception.ResourceNotFoundException;
import com.example.hireflow.exception.UnauthorizedException;
import com.example.hireflow.mapper.CompanyMapper;
import com.example.hireflow.model.Company;
import com.example.hireflow.model.User;
import com.example.hireflow.repository.CompanyRepository;
import com.example.hireflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CompanyMapper companyMapper;

    @CacheEvict(value = "companies", allEntries = true)
    public CompanyResponse create(CompanyRequest request, String recruiterEmail) {
        User recruiter = getUserByEmail(recruiterEmail);
        Company company = companyMapper.toEntity(request);
        company.setRecruiter(recruiter);
        return companyMapper.toResponse(companyRepository.save(company));
    }

    @Cacheable("companies")
    public List<CompanyResponse> getAll() {
        return companyRepository.findAll()
                .stream()
                .map(companyMapper::toResponse)
                .toList();
    }

    public CompanyResponse getById(Long id) {
        return companyMapper.toResponse(findById(id));
    }

    @CacheEvict(value = "companies", allEntries = true)
    public CompanyResponse update(Long id, CompanyRequest request, String requesterEmail) {
        Company company = findById(id);
        checkOwnership(company, requesterEmail);
        companyMapper.updateFromRequest(request, company);
        return companyMapper.toResponse(companyRepository.save(company));
    }

    @CacheEvict(value = "companies", allEntries = true)
    public void delete(Long id, String requesterEmail) {
        Company company = findById(id);
        checkOwnership(company, requesterEmail);
        companyRepository.delete(company);
    }

    public List<CompanyResponse> getMyCompanies(String recruiterEmail) {
        User recruiter = getUserByEmail(recruiterEmail);
        return companyRepository.findByRecruiterId(recruiter.getId())
                .stream()
                .map(companyMapper::toResponse)
                .toList();
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private void checkOwnership(Company company, String requesterEmail) {
        if (!company.getRecruiter().getEmail().equals(requesterEmail)) {
            throw new UnauthorizedException("You do not own this company");
        }
    }
}
