package com.example.demo.global.security.jwt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        @NotBlank
        String issuer,
        @NotNull
        Duration accessTokenExpiration,
        @NotNull
        Duration refreshTokenExpiration,
        @NotBlank
        String privateKeyPath,
        @NotBlank
        String publicKeyPath
) {}
