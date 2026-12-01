
package com.hrportal.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.HrApplicationResponse;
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
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "HR application not found."));

        if (!"PENDING".equals(hr.getStatus())) {
            throw new IllegalArgumentException(
                    "This HR application has already been processed.");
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
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "HR application not found."));

        hrUserRepository.delete(hr);

        return "HR application deleted successfully.";
    }
}
