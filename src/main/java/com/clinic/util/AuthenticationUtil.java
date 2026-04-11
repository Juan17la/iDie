package com.clinic.util;

import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationUtil {

    public static String extractEmailFromClaims(Claims claims) {
        return claims.getSubject();
    }

    public static String extractRoleFromClaims(Claims claims) {
        return claims.get("role", String.class);
    }
}
