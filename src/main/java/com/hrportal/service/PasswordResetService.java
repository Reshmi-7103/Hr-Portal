
package com.hrportal.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.entity.Candidate;
import com.hrportal.entity.EmployeeAccount;
import com.hrportal.entity.HrUser;
import com.hrportal.entity.PasswordResetOtp;
import com.hrportal.entity.SuperAdmin;

import com.hrportal.repository.CandidateRepository;
import com.hrportal.repository.EmployeeAccountRepository;
import com.hrportal.repository.HrUserRepository;
import com.hrportal.repository.PasswordResetOtpRepository;
import com.hrportal.repository.SuperAdminRepository;

@Service
public class PasswordResetService {

    private final PasswordResetOtpRepository otpRepository;
    private final SuperAdminRepository superAdminRepository;
    private final HrUserRepository hrUserRepository;
    private final EmployeeAccountRepository employeeAccountRepository;
    private final CandidateRepository candidateRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            PasswordResetOtpRepository otpRepository,
            SuperAdminRepository superAdminRepository,
            HrUserRepository hrUserRepository,
            EmployeeAccountRepository employeeAccountRepository,
            CandidateRepository candidateRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender) {

        this.otpRepository = otpRepository;
        this.superAdminRepository = superAdminRepository;
        this.hrUserRepository = hrUserRepository;
        this.employeeAccountRepository = employeeAccountRepository;
        this.candidateRepository = candidateRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    // Sends a password reset OTP to an eligible registered account.
    @Transactional
    public String sendResetOtp(String email, String role) {

        email = normalizeEmail(email);
        role = normalizeRole(role);

        String responseMessage =
                "If an eligible account exists, a password reset OTP will be sent.";

        if (!isEligibleAccount(email, role)) {
            return responseMessage;
        }

        int otpNumber = 100000 + secureRandom.nextInt(900000);
        String otp = String.valueOf(otpNumber);

        otpRepository.deleteByEmailAndRole(email, role);

        PasswordResetOtp resetOtp = new PasswordResetOtp();
        resetOtp.setEmail(email);
        resetOtp.setRole(role);
        resetOtp.setOtpHash(passwordEncoder.encode(otp));
        resetOtp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        resetOtp.setVerified(false);
        resetOtp.setAttempts(0);

        otpRepository.save(resetOtp);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("HR Portal - Password Reset OTP");
        message.setText(
                "Hello,\n\n"
                + "Your password reset OTP is: " + otp
                + "\n\nThis OTP is valid for 5 minutes."
                + "\nYou have a maximum of 5 verification attempts."
                + "\n\nIf you did not request a password reset, please ignore this email."
                + "\n\nRegards,\nHR Portal Team"
        );

        mailSender.send(message);

        return responseMessage;
    }

    // Verifies the OTP and generates a secure password reset token.
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public Map<String, String> verifyResetOtp(
            String email, String role, String enteredOtp) {

        email = normalizeEmail(email);
        role = normalizeRole(role);

        if (enteredOtp == null || !enteredOtp.matches("\\d{6}")) {
            throw new IllegalArgumentException(
                    "Please enter a valid 6-digit OTP.");
        }

        PasswordResetOtp resetOtp = otpRepository
                .findTopByEmailAndRoleOrderByCreatedAtDesc(email, role)
                .orElseThrow(() -> new IllegalArgumentException(
                        "OTP not found. Please request a new OTP."));

        if (resetOtp.isVerified()) {
            throw new IllegalArgumentException(
                    "OTP has already been verified. Please continue with password reset.");
        }

        if (LocalDateTime.now().isAfter(resetOtp.getExpiresAt())) {
            otpRepository.delete(resetOtp);
            throw new IllegalArgumentException(
                    "OTP has expired. Please request a new OTP.");
        }

        if (resetOtp.getAttempts() >= 5) {
            otpRepository.delete(resetOtp);
            throw new IllegalArgumentException(
                    "Maximum OTP attempts exceeded. Please request a new OTP.");
        }

        if (!passwordEncoder.matches(enteredOtp, resetOtp.getOtpHash())) {

            resetOtp.setAttempts(resetOtp.getAttempts() + 1);

            if (resetOtp.getAttempts() >= 5) {
                otpRepository.delete(resetOtp);
                throw new IllegalArgumentException(
                        "Maximum OTP attempts exceeded. Please request a new OTP.");
            }

            otpRepository.save(resetOtp);

            throw new IllegalArgumentException(
                    "Invalid OTP. Attempts remaining: "
                    + (5 - resetOtp.getAttempts()));
        }

        if (!isEligibleAccount(email, role)) {
            otpRepository.delete(resetOtp);
            throw new IllegalArgumentException(
                    "This account is not eligible for password reset.");
        }

        // Generates a cryptographically secure random reset token.
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        String resetToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);

        // Stores only the SHA-256 hash of the reset token.
        resetOtp.setResetTokenHash(hashToken(resetToken));
        resetOtp.setVerified(true);

        // Gives the verified reset token a separate 5-minute validity period.
        resetOtp.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(resetOtp);

        Map<String, String> response = new HashMap<>();
        response.put("message", "OTP verified successfully.");
        response.put("resetToken", resetToken);

        return response;
    }

    // Updates the password only after validating the reset token.
    @Transactional
    public String resetPassword(
            String email,
            String role,
            String resetToken,
            String newPassword) {

        email = normalizeEmail(email);
        role = normalizeRole(role);

        if (resetToken == null || resetToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Password reset token is required.");
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        PasswordResetOtp resetOtp = otpRepository
                .findTopByEmailAndRoleOrderByCreatedAtDesc(email, role)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Password reset verification not found. Please start again."));

        if (!resetOtp.isVerified()
                || resetOtp.getResetTokenHash() == null) {

            throw new IllegalArgumentException(
                    "Please verify your OTP before resetting the password.");
        }

        if (LocalDateTime.now().isAfter(resetOtp.getExpiresAt())) {
            otpRepository.delete(resetOtp);
            throw new IllegalArgumentException(
                    "Password reset session expired. Please start again.");
        }

        String enteredTokenHash = hashToken(resetToken);

        if (!MessageDigest.isEqual(
                enteredTokenHash.getBytes(StandardCharsets.UTF_8),
                resetOtp.getResetTokenHash().getBytes(StandardCharsets.UTF_8))) {

            throw new IllegalArgumentException(
                    "Invalid password reset token.");
        }

        if (!isEligibleAccount(email, role)) {
            otpRepository.delete(resetOtp);
            throw new IllegalArgumentException(
                    "This account is not eligible for password reset.");
        }

        String encodedPassword = passwordEncoder.encode(newPassword);

        switch (role) {

            case "SUPER_ADMIN":
                SuperAdmin superAdmin =
                        superAdminRepository.findByEmail(email);
                superAdmin.setPassword(encodedPassword);
                superAdminRepository.save(superAdmin);
                break;

            case "HR":
                HrUser hr = hrUserRepository.findByEmail(email);
                hr.setPassword(encodedPassword);
                hrUserRepository.save(hr);
                break;

            case "EMPLOYEE":
                EmployeeAccount employeeAccount =
                        employeeAccountRepository
                                .findByEmployee_EmailIgnoreCase(email)
                                .orElseThrow();

                employeeAccount.setPassword(encodedPassword);
                employeeAccountRepository.save(employeeAccount);
                break;

            case "CANDIDATE":
                Candidate candidate =
                        candidateRepository.findByEmail(email)
                                .orElseThrow();

                candidate.setPassword(encodedPassword);
                candidateRepository.save(candidate);
                break;

            default:
                throw new IllegalArgumentException("Invalid user role.");
        }

        // Deletes the reset record so the token cannot be reused.
        otpRepository.delete(resetOtp);

        return "Password reset successfully.";
    }

    // Checks whether the requested account is eligible for password reset.
    private boolean isEligibleAccount(String email, String role) {

        switch (role) {

            case "SUPER_ADMIN":
                return superAdminRepository.findByEmail(email) != null;

            case "HR":
                HrUser hr = hrUserRepository.findByEmail(email);

                return hr != null
                        && "APPROVED".equalsIgnoreCase(hr.getStatus())
                        && hr.isActive()
                        && hr.isEmailVerified();

            case "EMPLOYEE":
                Optional<EmployeeAccount> employeeAccount =
                        employeeAccountRepository
                                .findByEmployee_EmailIgnoreCase(email);

                return employeeAccount.isPresent()
                        && "ACTIVE".equalsIgnoreCase(
                                employeeAccount.get()
                                        .getEmployee().getStatus());

            case "CANDIDATE":
                Optional<Candidate> candidate =
                        candidateRepository.findByEmail(email);

                return candidate.isPresent()
                        && "ACTIVE".equalsIgnoreCase(
                                candidate.get().getAccountStatus());

            default:
                return false;
        }
    }

    // Generates a SHA-256 hash for the reset token.
    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Unable to process password reset token.", exception);
        }
    }

    // Normalizes email addresses before database lookup.
    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Validates and normalizes the selected user role.
    private String normalizeRole(String role) {

        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("User role is required.");
        }

        String normalizedRole =
                role.trim().toUpperCase(Locale.ROOT);

        if (!normalizedRole.equals("SUPER_ADMIN")
                && !normalizedRole.equals("HR")
                && !normalizedRole.equals("EMPLOYEE")
                && !normalizedRole.equals("CANDIDATE")) {

            throw new IllegalArgumentException("Invalid user role.");
        }

        return normalizedRole;
    }
}
