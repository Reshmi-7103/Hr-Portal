
package com.hrportal.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrportal.dto.EmployeeLoginRequest;
import com.hrportal.dto.EmployeeLoginResponse;
import com.hrportal.dto.EmployeeSetPasswordRequest;
import com.hrportal.entity.Employee;
import com.hrportal.entity.EmployeeAccount;
import com.hrportal.entity.EmployeeOtpVerification;
import com.hrportal.repository.EmployeeAccountRepository;
import com.hrportal.repository.EmployeeOtpVerificationRepository;
import com.hrportal.repository.EmployeeRepository;

/**
 * Handles employee account activation, OTP verification,
 * password creation and employee login.
 *
 * Employees cannot register themselves. HR must create their
 * employee record before they can activate a portal account.
 */
@Service
public class EmployeeAuthService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeAccountRepository employeeAccountRepository;
    private final EmployeeOtpVerificationRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${spring.mail.username}")
    private String senderEmail;

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int MAX_OTP_ATTEMPTS = 5;
    private static final int ACTIVATION_TOKEN_EXPIRY_MINUTES = 10;
    private static final int RESEND_WAIT_SECONDS = 60;

    public EmployeeAuthService(
            EmployeeRepository employeeRepository,
            EmployeeAccountRepository employeeAccountRepository,
            EmployeeOtpVerificationRepository otpRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JavaMailSender mailSender) {

        this.employeeRepository = employeeRepository;
        this.employeeAccountRepository = employeeAccountRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
    }

    /**
     * Starts activation after matching the employee code
     * and registered email with an existing active employee.
     */
    @Transactional
    public String sendActivationOtp(String employeeCode, String email) {

        String normalizedCode = employeeCode.trim().toUpperCase();
        String normalizedEmail = email.trim().toLowerCase();

        Employee employee =
                employeeRepository.findByEmployeeCode(normalizedCode);

        if (employee == null
                || !employee.getEmail().equalsIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Employee code or registered email is incorrect.");
        }

        if (!"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
            throw new IllegalStateException(
                    "Your employee account is inactive. Please contact HR.");
        }

        if (employeeAccountRepository.existsByEmployee_Id(employee.getId())) {
            throw new IllegalStateException(
                    "Your employee portal account is already activated.");
        }

        // Prevent repeated OTP requests within the resend cooldown.
        var previousOtp =
                otpRepository.findTopByEmailIgnoreCaseOrderByCreatedAtDesc(
                        normalizedEmail);

        if (previousOtp.isPresent()
                && previousOtp.get().getCreatedAt() != null
                && previousOtp.get().getCreatedAt()
                    .plusSeconds(RESEND_WAIT_SECONDS)
                    .isAfter(LocalDateTime.now())) {

            throw new IllegalStateException(
                    "Please wait before requesting another OTP.");
        }

        // Generate a secure six-digit OTP.
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));

        // Remove previous OTP records before saving the new one.
        otpRepository.deleteByEmailIgnoreCase(normalizedEmail);

        EmployeeOtpVerification verification =
                new EmployeeOtpVerification();

        verification.setEmail(normalizedEmail);
        verification.setOtpHash(passwordEncoder.encode(otp));
        verification.setCreatedAt(LocalDateTime.now());
        verification.setExpiresAt(
                LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        verification.setVerified(false);
        verification.setAttempts(0);

        otpRepository.save(verification);

        // Send OTP to the employee's registered email address.
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(normalizedEmail);
        message.setSubject("HR Portal - Employee Account Activation");
        message.setText(
                "Hello " + employee.getName() + ",\n\n"
                + "Your HR Portal account activation OTP is: " + otp
                + "\n\nThis OTP is valid for 5 minutes."
                + "\nDo not share this OTP with anyone."
                + "\n\nRegards,\nHR Portal Team");

        mailSender.send(message);

        return "OTP sent successfully to your registered email.";
    }

    /**
     * Verifies the OTP and returns a short-lived activation token.
     * The raw activation token is never stored in the database.
     */
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public String verifyActivationOtp(String email, String otp) {

        String normalizedEmail = email.trim().toLowerCase();

        EmployeeOtpVerification verification =
                otpRepository
                    .findTopByEmailIgnoreCaseOrderByCreatedAtDesc(
                            normalizedEmail)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No activation OTP found. Please request a new OTP."));

        if (verification.isVerified()) {
            throw new IllegalStateException(
                    "This OTP has already been verified.");
        }

        if (verification.getExpiresAt() == null
                || verification.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "OTP has expired. Please request a new OTP.");
        }

        if (verification.getAttempts() >= MAX_OTP_ATTEMPTS) {
            throw new IllegalStateException(
                    "Maximum OTP attempts exceeded. Please request a new OTP.");
        }

        if (!passwordEncoder.matches(otp, verification.getOtpHash())) {

            verification.setAttempts(verification.getAttempts() + 1);
            otpRepository.save(verification);

            throw new IllegalArgumentException("Invalid OTP.");
        }

        // Create a cryptographically random, one-time activation token.
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        String activationToken =
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(tokenBytes);

        verification.setVerified(true);
        verification.setActivationTokenHash(
                sha256(activationToken));
        verification.setActivationTokenExpiresAt(
                LocalDateTime.now().plusMinutes(
                        ACTIVATION_TOKEN_EXPIRY_MINUTES));

        otpRepository.save(verification);

        return activationToken;
    }

    /**
     * Creates the employee login account after OTP verification.
     */
    @Transactional
    public String setPassword(EmployeeSetPasswordRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException(
                    "Password and confirm password do not match.");
        }

        String tokenHash = sha256(request.getActivationToken());

        EmployeeOtpVerification verification =
                otpRepository
                    .findByActivationTokenHashAndVerifiedTrue(tokenHash)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Invalid or already used activation token."));

        if (verification.getActivationTokenExpiresAt() == null
                || verification.getActivationTokenExpiresAt()
                    .isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Activation session expired. Please verify OTP again.");
        }

        Employee employee =
                employeeRepository.findByEmail(verification.getEmail());

        if (employee == null
                || !"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
            throw new IllegalStateException(
                    "Employee account is inactive or does not exist.");
        }

        if (employeeAccountRepository.existsByEmployee_Id(employee.getId())) {
            throw new IllegalStateException(
                    "Employee account is already activated.");
        }

        EmployeeAccount account = new EmployeeAccount();
        account.setEmployee(employee);
        account.setPassword(
                passwordEncoder.encode(request.getPassword()));

        employeeAccountRepository.save(account);

        // Delete the OTP record so the activation token cannot be reused.
        otpRepository.delete(verification);

        return "Employee account activated successfully. You can now log in.";
    }

    /**
     * Authenticates an active employee and issues an EMPLOYEE JWT.
     */
    @Transactional(readOnly = true)
    public EmployeeLoginResponse login(EmployeeLoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        Employee employee = employeeRepository.findByEmail(email);

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Invalid email or password.");
        }

        if (!"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
            throw new IllegalStateException(
                    "Your employee account is inactive. Please contact HR.");
        }

        EmployeeAccount account =
                employeeAccountRepository
                    .findByEmployee_EmailIgnoreCase(email)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Employee account is not activated yet."));

        if (!passwordEncoder.matches(
                request.getPassword(), account.getPassword())) {
            throw new IllegalArgumentException(
                    "Invalid email or password.");
        }

        String token = jwtService.generateToken(email, "EMPLOYEE");

        return new EmployeeLoginResponse(
                token,
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getName(),
                employee.getEmail(),
                "EMPLOYEE");
    }

    /**
     * Creates a SHA-256 hexadecimal hash for activation tokens.
     */
    private String sha256(String value) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to process activation token.", exception);
        }
    }
}
