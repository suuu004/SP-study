package com.example.demo.global.security.jwt;

public record TokenPair(
        AccessToken accessToken,
        String refreshToken
) {
}
