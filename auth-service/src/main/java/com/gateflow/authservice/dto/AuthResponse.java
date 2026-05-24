package com.gateflow.authservice.dto;

import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,  // seconds
        UUID tenantId,
        String email,
        String companyName
) {
    public static AuthResponse of(String token, long expiresIn,
                                  UUID tenantId, String email, String companyName) {
        return new AuthResponse(token, "Bearer", expiresIn, tenantId, email, companyName);
    }
}