package com.example.hireflow.controller;

import com.example.hireflow.dto.request.ApplicationRequest;
import com.example.hireflow.dto.request.UpdateStatusRequest;
import com.example.hireflow.dto.response.ApplicationResponse;
import com.example.hireflow.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    /**
     * POST /applications/apply/{jobId}
     * CANDIDATE submits an application for a job.
     */
    @PostMapping("/apply/{jobId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApplicationResponse> apply(@PathVariable Long jobId,
                                                      @RequestBody ApplicationRequest request,
                                                      Principal principal) {
        return new ResponseEntity<>(
                applicationService.apply(jobId, request, principal.getName()), HttpStatus.CREATED);
    }

    /**
     * GET /applications/mine?page=0&size=10
     * CANDIDATE → sees their own applications.
     * RECRUITER → sees applications on their job posts.
     */
    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('CANDIDATE','RECRUITER')")
    public ResponseEntity<Page<ApplicationResponse>> getMyApplications(
            Principal principal,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(
                applicationService.getMyApplications(principal.getName(), pageable));
    }

    /**
     * PUT /applications/{id}/status
     * RECRUITER accepts or rejects an application.
     * Triggers an async email to the candidate.
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApplicationResponse> updateStatus(@PathVariable Long id,
                                                             @Valid @RequestBody UpdateStatusRequest request,
                                                             Principal principal) {
        return ResponseEntity.ok(
                applicationService.updateStatus(id, request, principal.getName()));
    }

    /**
     * DELETE /applications/{id}
     * CANDIDATE withdraws their application.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<String> withdraw(@PathVariable Long id, Principal principal) {
        applicationService.withdraw(id, principal.getName());
        return ResponseEntity.ok("Application withdrawn successfully");
    }
}
