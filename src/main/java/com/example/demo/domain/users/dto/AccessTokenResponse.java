package com.example.demo.domain.users.dto;

import com.example.demo.global.security.jwt.AccessToken;
import java.time.Instant;

public record AccessTokenResponse(
        String accessToken,
        Instant expiresAt
) {
    public static AccessTokenResponse from(AccessToken accessToken) {
        return new AccessTokenResponse(accessToken.value(), accessToken.expiresAt());
    }
}
