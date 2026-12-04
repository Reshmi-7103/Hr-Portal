
package com.hrportal.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.EmployeeActivationRequest;
import com.hrportal.dto.EmployeeLoginRequest;
import com.hrportal.dto.EmployeeSetPasswordRequest;
import com.hrportal.dto.EmployeeVerifyOtpRequest;
import com.hrportal.dto.EmployeeVerifyOtpResponse;
import com.hrportal.service.EmployeeAuthService;

import jakarta.validation.Valid;

/**
 * Public endpoints for employee account activation and login.
 *
 * These endpoints do not provide employee self-registration.
 * The employee must already exist in the HR-created employee list.
 */
@RestController
@RequestMapping("/api/employee-auth")
public class EmployeeAuthController {

    private final EmployeeAuthService employeeAuthService;

    public EmployeeAuthController(
            EmployeeAuthService employeeAuthService) {
        this.employeeAuthService = employeeAuthService;
    }

    /**
     * Validates employee code and registered email,
     * then sends an activation OTP.
     */
    @PostMapping("/activate")
    public ResponseEntity<Map<String, String>> activate(
            @Valid @RequestBody EmployeeActivationRequest request) {

        String message = employeeAuthService.sendActivationOtp(
                request.getEmployeeCode(),
                request.getEmail());

        return ResponseEntity.accepted()
                .body(Map.of("message", message));
    }

    /**
     * Verifies the employee's email OTP.
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<EmployeeVerifyOtpResponse> verifyOtp(
            @Valid @RequestBody EmployeeVerifyOtpRequest request) {

        String activationToken =
                employeeAuthService.verifyActivationOtp(
                        request.getEmail(),
                        request.getOtp());

        EmployeeVerifyOtpResponse response =
                new EmployeeVerifyOtpResponse(
                        "OTP verified successfully. Set your password.",
                        activationToken);

        return ResponseEntity.ok(response);
    }

    /**
     * Sets the password using the temporary activation token.
     */
    @PostMapping("/set-password")
    public ResponseEntity<Map<String, String>> setPassword(
            @Valid @RequestBody EmployeeSetPasswordRequest request) {

        String message =
                employeeAuthService.setPassword(request);

        return ResponseEntity.ok(
                Map.of("message", message));
    }

    /**
     * Logs in an activated and active employee.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody EmployeeLoginRequest request) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(employeeAuthService.login(request));
    }
}
