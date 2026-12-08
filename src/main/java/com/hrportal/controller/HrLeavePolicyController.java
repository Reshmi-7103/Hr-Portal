
package com.hrportal.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.LeavePolicyRequest;
import com.hrportal.dto.LeavePolicyResponse;
import com.hrportal.service.LeavePolicyService;

import jakarta.validation.Valid;

/**
 * Provides HR endpoints for managing yearly leave policies.
 */
@RestController
@RequestMapping("/api/hr/leave-policies")
public class HrLeavePolicyController {

    private final LeavePolicyService leavePolicyService;

    public HrLeavePolicyController(LeavePolicyService leavePolicyService) {
        this.leavePolicyService = leavePolicyService;
    }

    /**
     * Retrieves active leave policies for the requested year.
     */
    @GetMapping
    public ResponseEntity<List<LeavePolicyResponse>> getPoliciesByYear(
            @RequestParam Integer year) {

        return ResponseEntity.ok(
                leavePolicyService.getPoliciesByYear(year)
        );
    }

    /**
     * Creates or updates a leave policy for the requested year.
     */
    @PutMapping
    public ResponseEntity<LeavePolicyResponse> savePolicy(
            @Valid @RequestBody LeavePolicyRequest request) {

        return ResponseEntity.ok(
                leavePolicyService.savePolicy(request)
        );
    }
}
