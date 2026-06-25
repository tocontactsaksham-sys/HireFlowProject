package com.example.hireflow.controller;

import com.example.hireflow.dto.request.JobPostRequest;
import com.example.hireflow.dto.response.JobPostResponse;
import com.example.hireflow.service.JobPostService;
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
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobPostController {

    private final JobPostService jobPostService;

    /**
     * POST /jobs
     * Only a RECRUITER can create a job post.
     */
    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<JobPostResponse> create(@Valid @RequestBody JobPostRequest request,
                                                   Principal principal) {
        return new ResponseEntity<>(
                jobPostService.create(request, principal.getName()), HttpStatus.CREATED);
    }

    /**
     * GET /jobs?title=&location=&minSalary=&maxSalary=&page=0&size=10&sort=createdAt,desc
     * Public search with optional filters + Spring Pageable.
     */
    @GetMapping
    public ResponseEntity<Page<JobPostResponse>> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return ResponseEntity.ok(
                jobPostService.search(title, location, minSalary, maxSalary, pageable));
    }

    /**
     * GET /jobs/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<JobPostResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(jobPostService.getById(id));
    }

    /**
     * PUT /jobs/{id}
     * Only the RECRUITER who owns the post can update it.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<JobPostResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody JobPostRequest request,
                                                   Principal principal) {
        return ResponseEntity.ok(jobPostService.update(id, request, principal.getName()));
    }

    /**
     * PATCH /jobs/{id}/toggle
     * Toggle active/inactive without a full update.
     */
    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<JobPostResponse> toggleActive(@PathVariable Long id,
                                                         Principal principal) {
        return ResponseEntity.ok(jobPostService.toggleActive(id, principal.getName()));
    }

    /**
     * DELETE /jobs/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id, Principal principal) {
        jobPostService.delete(id, principal.getName());
        return ResponseEntity.ok("Job post deleted with id: " + id);
    }
}
