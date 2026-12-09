package com.example.demo.global.security.jwt;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.io.IOException;

// refresh 토큰을 쿠키로 설정해 전달
@Component
@RequiredArgsConstructor
public class RefreshTokenCookieManager {
    private static final String REFRESH_TOKEN_COOKIE_NAME = "refresh_token";

    private final JwtProperties jwtProperties;

    public void add(HttpServletResponse response, String refreshToken){
        ResponseCookie cookie = ResponseCookie
                .from(REFRESH_TOKEN_COOKIE_NAME, refreshToken)
                .httpOnly(true)
                .secure(false)  // 로컬용
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(jwtProperties.refreshTokenExpiration())
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
