package com.example.hireflow.service;

import com.example.hireflow.dto.request.JobPostRequest;
import com.example.hireflow.dto.response.JobPostResponse;
import com.example.hireflow.exception.ResourceNotFoundException;
import com.example.hireflow.exception.UnauthorizedException;
import com.example.hireflow.mapper.JobPostMapper;
import com.example.hireflow.model.Company;
import com.example.hireflow.model.JobPost;
import com.example.hireflow.repository.CompanyRepository;
import com.example.hireflow.repository.JobPostRepository;
import com.example.hireflow.repository.JobPostSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobPostService {

    private final JobPostRepository jobPostRepository;
    private final CompanyRepository companyRepository;
    private final JobPostMapper jobPostMapper;

    @CacheEvict(value = "jobs", allEntries = true)
    public JobPostResponse create(JobPostRequest request, String recruiterEmail) {
        Company company = getCompanyAndVerifyOwner(request.getCompanyId(), recruiterEmail);
        JobPost post = jobPostMapper.toEntity(request);
        post.setCompany(company);
        return jobPostMapper.toResponse(jobPostRepository.save(post));
    }

    // Dynamic search: all params are optional. Results are paginated.
    // Cached by Spring — evicted on any write operation.
    @Cacheable("jobs")
    public Page<JobPostResponse> search(String title,
                                        String location,
                                        Double minSalary,
                                        Double maxSalary,
                                        Pageable pageable) {
        Specification<JobPost> spec = Specification
                .where(JobPostSpecification.isActive())
                .and(JobPostSpecification.hasTitle(title))
                .and(JobPostSpecification.hasLocation(location))
                .and(JobPostSpecification.maxSalaryAtLeast(minSalary))
                .and(JobPostSpecification.minSalaryAtMost(maxSalary));

        return jobPostRepository.findAll(spec, pageable)
                .map(jobPostMapper::toResponse);
    }

    public JobPostResponse getById(Long id) {
        return jobPostMapper.toResponse(findById(id));
    }

    @CacheEvict(value = "jobs", allEntries = true)
    public JobPostResponse update(Long id, JobPostRequest request, String recruiterEmail) {
        JobPost post = findById(id);
        checkOwnership(post, recruiterEmail);
        jobPostMapper.updateFromRequest(request, post);
        return jobPostMapper.toResponse(jobPostRepository.save(post));
    }

    @CacheEvict(value = "jobs", allEntries = true)
    public void delete(Long id, String recruiterEmail) {
        JobPost post = findById(id);
        checkOwnership(post, recruiterEmail);
        jobPostRepository.delete(post);
    }

    @CacheEvict(value = "jobs", allEntries = true)
    public JobPostResponse toggleActive(Long id, String recruiterEmail) {
        JobPost post = findById(id);
        checkOwnership(post, recruiterEmail);
        post.setActive(!post.isActive());
        return jobPostMapper.toResponse(jobPostRepository.save(post));
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private JobPost findById(Long id) {
        return jobPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job post not found with id: " + id));
    }

    private Company getCompanyAndVerifyOwner(Long companyId, String recruiterEmail) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
        if (!company.getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new UnauthorizedException("You do not own this company");
        }
        return company;
    }

    private void checkOwnership(JobPost post, String recruiterEmail) {
        if (!post.getCompany().getRecruiter().getEmail().equals(recruiterEmail)) {
            throw new UnauthorizedException("You do not own this job post");
        }
    }
}
