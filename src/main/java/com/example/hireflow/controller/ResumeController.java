package com.example.hireflow.controller;

import com.example.hireflow.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;

@RestController
@RequestMapping("/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    /**
     * POST /resume
     * CANDIDATE uploads their PDF resume (multipart/form-data, field name = "file").
     * Replaces any previously uploaded resume.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file,
                                          Principal principal) throws IOException {
        return ResponseEntity.ok(resumeService.upload(file, principal.getName()));
    }

    /**
     * GET /resume/{userId}
     * Any authenticated user can download a candidate's resume (e.g. recruiters reviewing applicants).
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Resource> download(@PathVariable Long userId) throws IOException {
        Resource resource = resumeService.download(userId);
        String contentType  = resumeService.getContentType(userId);
        String originalName = resumeService.getOriginalFileName(userId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + originalName + "\"")
                .body(resource);
    }
}
