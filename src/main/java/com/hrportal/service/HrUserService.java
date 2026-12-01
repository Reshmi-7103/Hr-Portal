
package com.hrportal.service;

import org.springframework.stereotype.Service;

import com.hrportal.entity.HrUser;
import com.hrportal.repository.HrUserRepository;

@Service
public class HrUserService {

    private final HrUserRepository hrUserRepository;

    public HrUserService(HrUserRepository hrUserRepository) {
        this.hrUserRepository = hrUserRepository;
    }

    // Check whether email already exists
    public boolean isEmailAlreadyRegistered(String email) {
        return hrUserRepository.existsByEmail(email);
    }

    // Find HR by email
    public HrUser getHrUserByEmail(String email) {
        return hrUserRepository.findByEmail(email);
    }
}
