
package com.hrportal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hrportal.dto.LoginRequest;
import com.hrportal.dto.LoginResponse;
import com.hrportal.dto.HrLoginRequest;
import com.hrportal.dto.HrLoginResponse;
import com.hrportal.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // SUPER ADMIN LOGIN

    @PostMapping("/super-admin/login")
    public ResponseEntity<LoginResponse> superAdminLogin(
            @RequestBody LoginRequest request) {

        LoginResponse response =
                authService.superAdminLogin(request);

        return ResponseEntity.ok(response);
    }

    // HR LOGIN

    @PostMapping("/hr/login")
    public ResponseEntity<HrLoginResponse> hrLogin(
            @RequestBody HrLoginRequest request) {

        HrLoginResponse response =
                authService.hrLogin(request);

        return ResponseEntity.ok(response);
    }
}
