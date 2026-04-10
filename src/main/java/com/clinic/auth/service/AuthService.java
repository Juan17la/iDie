package com.clinic.auth.service;

import com.clinic.auth.dto.request.LoginRequest;
import com.clinic.auth.dto.request.RegisterRequest;
import com.clinic.auth.dto.response.LoginResponse;
import com.clinic.auth.dto.response.LogoutResponse;
import com.clinic.auth.dto.response.RegisterResponse;
import com.clinic.auth.dto.response.ValidateResponse;
import com.clinic.auth.entity.User;
import com.clinic.auth.repository.TokenBlacklistRepository;
import com.clinic.auth.repository.UserRepository;
import com.clinic.exception.DuplicateEmailException;
import com.clinic.exception.InvalidCredentialsException;
import com.clinic.exception.InvalidTokenException;
import com.clinic.util.Constants;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       TokenBlacklistRepository tokenBlacklistRepository,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(Constants.INVALID_CREDENTIALS));

        if (!user.getPasswordHash().equals(request.getPasswordHash())) {
            throw new InvalidCredentialsException(Constants.INVALID_CREDENTIALS);
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole());

        return LoginResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole())
                .expiresIn(jwtService.getExpiration())
                .build();
    }

    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(Constants.EMAIL_ALREADY_EXISTS);
        }

        String userId = UUID.randomUUID().toString();
        String role = request.getRole().trim().toUpperCase();
        String passwordHash = sha256(request.getPassword());
        LocalDateTime createdAt = LocalDateTime.now();

        User user = User.builder()
                .id(userId)
            .email(request.getEmail().trim().toLowerCase())
                .passwordHash(passwordHash)
                .role(role)
                .createdAt(createdAt)
                .build();

        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), user.getRole());

        return RegisterResponse.builder()
                .id(userId)
            .email(user.getEmail())
                .role(user.getRole())
                .createdAt(createdAt)
                .token(token)
                .expiresIn(jwtService.getExpiration())
                .build();
    }

    public ValidateResponse validate(String authHeader) {
        String token = extractToken(authHeader);

        if (tokenBlacklistRepository.isBlacklisted(token)) {
            throw new InvalidTokenException(Constants.TOKEN_INVALID);
        }

        Claims claims = jwtService.validateToken(token);
        if (claims == null) {
            throw new InvalidTokenException(Constants.TOKEN_INVALID);
        }

        return ValidateResponse.builder()
                .valid(true)
            .email(claims.getSubject())
                .role(claims.get("role", String.class))
                .build();
    }

    public LogoutResponse logout(String authHeader) {
        String token = extractToken(authHeader);
        Claims claims = jwtService.validateToken(token);

        if (claims == null) {
            throw new InvalidTokenException(Constants.TOKEN_INVALID);
        }

        tokenBlacklistRepository.blacklist(token);

        return LogoutResponse.builder()
            .email(claims.getSubject())
                .build();
    }

    private String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException(Constants.TOKEN_INVALID);
        }
        return authHeader.substring(7);
    }

    private String sha256(String rawValue) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawValue.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm not available", ex);
        }
    }
}
