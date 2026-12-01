
package com.hrportal.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.HrRegistrationDetailsRequest;
import com.hrportal.service.HrRegistrationService;
import com.hrportal.service.OtpService;

@RestController
@RequestMapping("/api/hr")
@CrossOrigin(origins = "http://localhost:5173")
public class HrRegistrationController {

    private final HrRegistrationService registrationService;
    private final OtpService otpService;

    public HrRegistrationController(
            HrRegistrationService registrationService,
            OtpService otpService) {

        this.registrationService = registrationService;
        this.otpService = otpService;
    }

    // API 1: Start HR Registration
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        registrationService.startRegistration(
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                request.getConfirmPassword()
        );

        return ResponseEntity.ok(
                "OTP sent successfully to your email."
        );
    }

    // API 2: Verify OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, String>> verifyOtp(
            @RequestBody VerifyOtpRequest request) {

        String token = otpService.verifyOtp(
                request.getEmail(),
                request.getOtp()
        );

        return ResponseEntity.ok(
                Map.of(
                    "message", "Email verified successfully.",
                    "verificationToken", token
                )
        );
    }

    // API 3: Complete HR Registration
    @PostMapping("/complete-registration")
    public ResponseEntity<String> completeRegistration(
            @RequestBody HrRegistrationDetailsRequest request) {

        registrationService.completeRegistration(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                    "Registration successful. Waiting for Super Admin approval."
                );
    }

    // Step 1 Request DTO
    public static class RegisterRequest {

        private String name;
        private String email;
        private String password;
        private String confirmPassword;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) {
            this.confirmPassword = confirmPassword;
        }
    }

    // OTP Request DTO
    public static class VerifyOtpRequest {

        private String email;
        private String otp;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getOtp() { return otp; }
        public void setOtp(String otp) { this.otp = otp; }
    }
}
