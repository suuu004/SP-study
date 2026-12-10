package com.example.demo.global.security.jwt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.time.Duration;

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
