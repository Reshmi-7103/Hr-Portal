package com.hrportal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.HrProfileResponse;
import com.hrportal.service.HrDashboardService;

@RestController
@RequestMapping("/api/hr/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class HrDashboardController {

    private final HrDashboardService hrDashboardService;

    public HrDashboardController(HrDashboardService hrDashboardService) {
        this.hrDashboardService = hrDashboardService;
    }

    @GetMapping("/profile")
    public ResponseEntity<HrProfileResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        HrProfileResponse profile =
                hrDashboardService.getMyProfile(email);

        return ResponseEntity.ok(profile);
    }
}