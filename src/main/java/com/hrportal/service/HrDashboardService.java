package com.hrportal.service;

import org.springframework.stereotype.Service;

import com.hrportal.dto.HrProfileResponse;
import com.hrportal.entity.HrUser;
import com.hrportal.repository.HrUserRepository;

@Service
public class HrDashboardService {

    private final HrUserRepository hrUserRepository;

    public HrDashboardService(HrUserRepository hrUserRepository) {
        this.hrUserRepository = hrUserRepository;
    }

    public HrProfileResponse getMyProfile(String email) {

        HrUser hr = hrUserRepository.findByEmail(email);

        if (hr == null) {
            throw new IllegalArgumentException("HR account not found.");
        }

        if (!"APPROVED".equals(hr.getStatus())) {
            throw new IllegalArgumentException("HR account is not active.");
        }

        return new HrProfileResponse(
                hr.getId(),
                hr.getName(),
                hr.getEmail(),
                hr.getPhone(),
                hr.getDateOfBirth(),
                hr.getDateOfJoining(),
                hr.getProfilePhotoUrl(),
                hr.getStatus()
        );
    }
}