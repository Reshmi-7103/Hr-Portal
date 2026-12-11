
package com.hrportal.controller;

import com.hrportal.dto.HrManagementResponse;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.HrApplicationResponse;
import com.hrportal.dto.HrStatusResponse;
import com.hrportal.service.HrAdminService;

@RestController
@RequestMapping("/api/admin/hr-applications")
@CrossOrigin(origins = "http://localhost:5173")
public class HrAdminController {

    private final HrAdminService hrAdminService;

    public HrAdminController(HrAdminService hrAdminService) {
        this.hrAdminService = hrAdminService;
    }

    @GetMapping("/pending")
    public ResponseEntity<List<HrApplicationResponse>> getPendingApplications() {

        List<HrApplicationResponse> applications =
                hrAdminService.getPendingApplications();

        return ResponseEntity.ok(applications);
    }

    // Returns total, approved, pending and rejected HR counts.
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getHrStatistics() {

        Map<String, Long> statistics =
                hrAdminService.getHrStatistics();

        return ResponseEntity.ok(statistics);
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<HrStatusResponse> approveHr(@PathVariable Long id) {

        HrStatusResponse response = hrAdminService.approveHr(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<HrStatusResponse> rejectHr(@PathVariable Long id) {

        HrStatusResponse response = hrAdminService.rejectHr(id);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteHrApplication(@PathVariable Long id) {

        String message = hrAdminService.deleteHrApplication(id);

        return ResponseEntity.ok(message);
    }
    
 // Returns all HR accounts for Super Admin management.
    @GetMapping("/all")
    public ResponseEntity<List<HrManagementResponse>> getAllHrAccounts() {

        List<HrManagementResponse> hrAccounts =
                hrAdminService.getAllHrAccounts();

        return ResponseEntity.ok(hrAccounts);
    }
    
 // Deactivates an approved HR account.
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateHr(@PathVariable Long id) {
        String message = hrAdminService.deactivateHr(id);
        return ResponseEntity.ok(message);
    }

    // Reactivates a previously deactivated HR account.
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<String> reactivateHr(@PathVariable Long id) {
        String message = hrAdminService.reactivateHr(id);
        return ResponseEntity.ok(message);
    }
}
