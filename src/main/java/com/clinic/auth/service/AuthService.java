package com.clinic.auth.service;

import com.clinic.auth.dto.request.LoginRequest;
import com.clinic.auth.dto.response.LoginResponse;
import com.clinic.auth.dto.response.LogoutResponse;
import com.clinic.auth.dto.response.ValidateResponse;
import com.clinic.auth.entity.User;
import com.clinic.auth.repository.TokenBlacklistRepository;
import com.clinic.auth.repository.UserRepository;
import com.clinic.exception.InvalidCredentialsException;
import com.clinic.exception.InvalidTokenException;
import com.clinic.util.Constants;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;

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
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException(Constants.INVALID_CREDENTIALS));

        if (!user.getPasswordHash().equals(request.getPasswordHash())) {
            throw new InvalidCredentialsException(Constants.INVALID_CREDENTIALS);
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole());

        return LoginResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole())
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
                .username(claims.getSubject())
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
                .username(claims.getSubject())
                .build();
    }

    private String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException(Constants.TOKEN_INVALID);
        }
        return authHeader.substring(7);
    }
}
