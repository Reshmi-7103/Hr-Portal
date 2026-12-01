
package com.hrportal.service;

import org.springframework.stereotype.Service;

import com.hrportal.entity.SuperAdmin;
import com.hrportal.repository.SuperAdminRepository;

@Service
public class SuperAdminService {

    private final SuperAdminRepository superAdminRepository;

    public SuperAdminService(SuperAdminRepository superAdminRepository) {
        this.superAdminRepository = superAdminRepository;
    }

    public boolean isEmailAlreadyRegistered(String email) {
        return superAdminRepository.existsByEmail(email);
    }

    public SuperAdmin getSuperAdminByEmail(String email) {
        return superAdminRepository.findByEmail(email);
    }
}
