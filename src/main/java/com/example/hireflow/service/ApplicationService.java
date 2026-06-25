package com.example.hireflow.service;

import com.example.hireflow.dto.request.ApplicationRequest;
import com.example.hireflow.dto.request.UpdateStatusRequest;
import com.example.hireflow.dto.response.ApplicationResponse;
import com.example.hireflow.exception.ResourceNotFoundException;
import com.example.hireflow.exception.UnauthorizedException;
import com.example.hireflow.mapper.ApplicationMapper;
import com.example.hireflow.model.Application;
import com.example.hireflow.model.JobPost;
import com.example.hireflow.model.User;
import com.example.hireflow.model.enums.Role;
import com.example.hireflow.repository.ApplicationRepository;
import com.example.hireflow.repository.JobPostRepository;
import com.example.hireflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobPostRepository     jobPostRepository;
    private final UserRepository        userRepository;
    private final ApplicationMapper     applicationMapper;
    private final EmailService          emailService;

    /** CANDIDATE applies to a job */
    public ApplicationResponse apply(Long jobId, ApplicationRequest request, String candidateEmail) {
        User candidate = getUserByEmail(candidateEmail);
        JobPost jobPost = getJobById(jobId);

        if (!jobPost.isActive()) {
            throw new IllegalStateException("This job post is no longer accepting applications");
        }
        if (applicationRepository.existsByCandidateIdAndJobPostId(candidate.getId(), jobId)) {
            throw new IllegalStateException("You have already applied for this job");
        }

        Application application = Application.builder()
                .candidate(candidate)
                .jobPost(jobPost)
                .coverLetter(request.getCoverLetter())
                .build();

        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    /** CANDIDATE sees their own applications; RECRUITER sees applications on their postings */
    public Page<ApplicationResponse> getMyApplications(String userEmail, Pageable pageable) {
        User user = getUserByEmail(userEmail);

        Page<Application> page = user.getRole() == Role.CANDIDATE
                ? applicationRepository.findByCandidateId(user.getId(), pageable)
                : applicationRepository.findByJobPostCompanyRecruiterId(user.getId(), pageable);

        return page.map(applicationMapper::toResponse);
    }

    /** RECRUITER accepts or rejects an application and notifies the candidate by email */
    public ApplicationResponse updateStatus(Long applicationId,
                                            UpdateStatusRequest request,
                                            String recruiterEmail) {
        Application application = findById(applicationId);
        verifyRecruiterOwnsApplication(application, recruiterEmail);

        application.setStatus(request.getStatus());
        Application saved = applicationRepository.save(application);

        // Async email — failure never breaks the response
        emailService.sendApplicationStatusUpdate(
                saved.getCandidate().getEmail(),
                saved.getCandidate().getName(),
                saved.getJobPost().getTitle(),
                saved.getStatus()
        );

        return applicationMapper.toResponse(saved);
    }

    /** CANDIDATE withdraws their own application */
    public void withdraw(Long applicationId, String candidateEmail) {
        Application application = findById(applicationId);
        if (!application.getCandidate().getEmail().equals(candidateEmail)) {
            throw new UnauthorizedException("You can only withdraw your own applications");
        }
        applicationRepository.delete(application);
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private Application findById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private JobPost getJobById(Long id) {
        return jobPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job post not found with id: " + id));
    }

    private void verifyRecruiterOwnsApplication(Application application, String recruiterEmail) {
        String postOwnerEmail = application.getJobPost().getCompany().getRecruiter().getEmail();
        if (!postOwnerEmail.equals(recruiterEmail)) {
            throw new UnauthorizedException("You do not manage this job post");
        }
    }
}
