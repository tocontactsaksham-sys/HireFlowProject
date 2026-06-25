package com.example.hireflow.controller;

import com.example.hireflow.dto.response.AdminStatsResponse;
import com.example.hireflow.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")   // every endpoint in this controller is ADMIN-only
public class AdminController {

    private final AdminService adminService;

    /**
     * GET /admin/stats
     * Returns platform-wide counts: users, companies, jobs, applications by status.
     */
    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }
}
