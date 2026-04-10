package com.clinic.auth.controller;

import com.clinic.auth.dto.request.LoginRequest;
import com.clinic.auth.dto.request.RegisterRequest;
import com.clinic.auth.dto.response.LoginResponse;
import com.clinic.auth.dto.response.RegisterResponse;
import com.clinic.auth.dto.response.LogoutResponse;
import com.clinic.auth.dto.response.ValidateResponse;
import com.clinic.auth.service.AuthService;
import com.clinic.util.ApiResponse;
import com.clinic.util.Constants;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok(Constants.LOGIN_SUCCESS, response));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.ok(Constants.REGISTER_SUCCESS, response));
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<ValidateResponse>> validate(
            @RequestHeader("Authorization") String authHeader) {
        ValidateResponse response = authService.validate(authHeader);
        return ResponseEntity.ok(ApiResponse.ok(Constants.TOKEN_VALID, response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<LogoutResponse>> logout(
            @RequestHeader("Authorization") String authHeader) {
        LogoutResponse response = authService.logout(authHeader);
        return ResponseEntity.ok(ApiResponse.ok(Constants.LOGOUT_SUCCESS, response));
    }
}
