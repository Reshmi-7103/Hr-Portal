
package com.hrportal.controller;

import java.util.List;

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

    @PatchMapping("/{id}/approve")
    public ResponseEntity<HrStatusResponse> approveHr(
            @PathVariable Long id) {

        HrStatusResponse response = hrAdminService.approveHr(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<HrStatusResponse> rejectHr(
            @PathVariable Long id) {

        HrStatusResponse response = hrAdminService.rejectHr(id);

        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteHrApplication(
            @PathVariable Long id) {

        String message = hrAdminService.deleteHrApplication(id);

        return ResponseEntity.ok(message);
    }
}
