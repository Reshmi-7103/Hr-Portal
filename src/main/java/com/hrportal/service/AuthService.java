
package com.hrportal.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hrportal.dto.LoginRequest;
import com.hrportal.dto.LoginResponse;
import com.hrportal.dto.HrLoginRequest;
import com.hrportal.dto.HrLoginResponse;

import com.hrportal.entity.SuperAdmin;
import com.hrportal.entity.HrUser;

import com.hrportal.repository.SuperAdminRepository;
import com.hrportal.repository.HrUserRepository;

@Service
public class AuthService {

    private final SuperAdminRepository superAdminRepository;
    private final HrUserRepository hrUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            SuperAdminRepository superAdminRepository,
            HrUserRepository hrUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.superAdminRepository = superAdminRepository;
        this.hrUserRepository = hrUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // SUPER ADMIN LOGIN

    public LoginResponse superAdminLogin(LoginRequest request) {

        if (request == null
                || request.getEmail() == null
                || request.getEmail().isBlank()
                || request.getPassword() == null
                || request.getPassword().isBlank()) {

            throw new IllegalArgumentException(
                    "Email and password are required.");
        }

        String email = request.getEmail().trim().toLowerCase();

        SuperAdmin admin = superAdminRepository.findByEmail(email);

        if (admin == null
                || !passwordEncoder.matches(
                        request.getPassword(), admin.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password.");
        }

        String token = jwtService.generateToken(
                admin.getEmail(), "SUPER_ADMIN");

        return new LoginResponse(
                token,
                admin.getName(),
                admin.getEmail(),
                "SUPER_ADMIN");
    }

    // HR LOGIN

    public HrLoginResponse hrLogin(HrLoginRequest request) {

        if (request == null
                || request.getEmail() == null
                || request.getEmail().isBlank()
                || request.getPassword() == null
                || request.getPassword().isBlank()) {

            throw new IllegalArgumentException(
                    "Email and password are required.");
        }

        String email = request.getEmail().trim().toLowerCase();

        HrUser hr = hrUserRepository.findByEmail(email);

        if (hr == null
                || !passwordEncoder.matches(
                        request.getPassword(), hr.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password.");
        }

        if (!hr.isEmailVerified()) {
            throw new IllegalArgumentException(
                    "Please verify your email first.");
        }

        if ("PENDING".equals(hr.getStatus())) {
            throw new IllegalArgumentException(
                    "Your registration is pending Super Admin approval.");
        }

        if ("REJECTED".equals(hr.getStatus())) {
            throw new IllegalArgumentException(
                    "Your registration has been rejected. Please contact the Super Admin.");
        }

        if (!"APPROVED".equals(hr.getStatus())) {
            throw new IllegalArgumentException(
                    "Your account is not active.");
        }

        String token = jwtService.generateToken(
                hr.getEmail(), "HR");

        return new HrLoginResponse(
                token,
                hr.getId(),
                hr.getName(),
                hr.getEmail(),
                "HR",
                hr.getStatus());
    }
}
