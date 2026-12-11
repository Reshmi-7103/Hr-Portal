
package com.hrportal.service;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.HrApplicationResponse;
import com.hrportal.dto.HrManagementResponse;
import com.hrportal.dto.HrStatusResponse;
import com.hrportal.entity.HrUser;
import com.hrportal.repository.HrUserRepository;

@Service
public class HrAdminService {

    private final HrUserRepository hrUserRepository;

    public HrAdminService(HrUserRepository hrUserRepository) {
        this.hrUserRepository = hrUserRepository;
    }

    @Transactional(readOnly = true)
    public List<HrApplicationResponse> getPendingApplications() {

        List<HrUser> pendingUsers =
                hrUserRepository.findByStatusOrderByCreatedAtDesc("PENDING");

        return pendingUsers.stream()
                .map(hr -> new HrApplicationResponse(
                        hr.getId(),
                        hr.getName(),
                        hr.getEmail(),
                        hr.getPhone(),
                        hr.getDateOfBirth(),
                        hr.getDateOfJoining(),
                        hr.getStatus(),
                        hr.getCreatedAt()
                ))
                .toList();
    }

    // Fetches HR counts for all registration statuses.
    @Transactional(readOnly = true)
    public Map<String, Long> getHrStatistics() {

        Map<String, Long> statistics = new LinkedHashMap<>();

        statistics.put("totalHr", hrUserRepository.count());
        statistics.put("approvedHr", hrUserRepository.countByStatus("APPROVED"));
        statistics.put("pendingHr", hrUserRepository.countByStatus("PENDING"));
        statistics.put("rejectedHr", hrUserRepository.countByStatus("REJECTED"));

        return statistics;
    }

    @Transactional
    public HrStatusResponse approveHr(Long id) {
        return updateHrStatus(id, "APPROVED");
    }

    @Transactional
    public HrStatusResponse rejectHr(Long id) {
        return updateHrStatus(id, "REJECTED");
    }

    private HrStatusResponse updateHrStatus(Long id, String newStatus) {

        HrUser hr = hrUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("HR application not found."));

        if (!"PENDING".equals(hr.getStatus())) {
            throw new IllegalArgumentException(
                    "This HR application has already been processed."
            );
        }

        hr.setStatus(newStatus);

        HrUser savedHr = hrUserRepository.save(hr);

        String message = newStatus.equals("APPROVED")
                ? "HR application approved successfully."
                : "HR application rejected successfully.";

        return new HrStatusResponse(
                savedHr.getId(),
                savedHr.getName(),
                savedHr.getEmail(),
                savedHr.getStatus(),
                message
        );
    }

    @Transactional
    public String deleteHrApplication(Long id) {

        HrUser hr = hrUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("HR application not found."));

        hrUserRepository.delete(hr);

        return "HR application deleted successfully.";
    }

    // Fetches all HR accounts for Super Admin management.
    @Transactional(readOnly = true)
    public List<HrManagementResponse> getAllHrAccounts() {

        List<HrUser> hrUsers =
                hrUserRepository.findAllByOrderByCreatedAtDesc();

        return hrUsers.stream()
                .map(hr -> new HrManagementResponse(
                        hr.getId(),
                        hr.getName(),
                        hr.getEmail(),
                        hr.getPhone(),
                        hr.getDateOfBirth(),
                        hr.getDateOfJoining(),
                        hr.getStatus(),
                        hr.isActive(),
                        hr.getCreatedAt()
                ))
                .toList();
    }

    // Deactivates an approved HR account.
    @Transactional
    public String deactivateHr(Long id) {

        HrUser hr = hrUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("HR account not found."));

        if (!"APPROVED".equals(hr.getStatus())) {
            throw new IllegalArgumentException(
                    "Only approved HR accounts can be deactivated."
            );
        }

        if (!hr.isActive()) {
            throw new IllegalArgumentException("HR account is already deactivated.");
        }

        hr.setActive(false);
        hrUserRepository.save(hr);

        return "HR account deactivated successfully.";
    }

    // Reactivates a previously deactivated HR account.
    @Transactional
    public String reactivateHr(Long id) {

        HrUser hr = hrUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("HR account not found."));

        if (!"APPROVED".equals(hr.getStatus())) {
            throw new IllegalArgumentException(
                    "Only approved HR accounts can be reactivated."
            );
        }

        if (hr.isActive()) {
            throw new IllegalArgumentException("HR account is already active.");
        }

        hr.setActive(true);
        hrUserRepository.save(hr);

        return "HR account reactivated successfully.";
    }
}
