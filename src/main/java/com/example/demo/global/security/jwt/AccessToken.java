package com.example.demo.global.security.jwt;

import java.time.Instant;

public record AccessToken(
        String value,
        Instant expiresAt
) {
}
