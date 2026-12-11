
package com.hrportal.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.service.PasswordResetService;

/**
 * Handles password reset requests for all HR Portal user roles.
 */
@RestController
@RequestMapping("/api/password-reset")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(
            PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    // Sends a password reset OTP to the registered email address.
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendResetOtp(
            @RequestBody Map<String, String> request) {

        String message = passwordResetService.sendResetOtp(
                request.get("email"),
                request.get("role")
        );

        return ResponseEntity.ok(Map.of("message", message));
    }

    // Verifies the OTP and returns a secure password reset token.
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyResetOtp(
            @RequestBody Map<String, String> request) {

        Map<String, String> response =
                passwordResetService.verifyResetOtp(
                        request.get("email"),
                        request.get("role"),
                        request.get("otp")
                );

        return ResponseEntity.ok(response);
    }

    // Resets the password using the verified reset token.
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody Map<String, String> request) {

        String message = passwordResetService.resetPassword(
                request.get("email"),
                request.get("role"),
                request.get("resetToken"),
                request.get("newPassword")
        );

        return ResponseEntity.ok(Map.of("message", message));
    }
}
