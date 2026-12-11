package com.example.demo.global.security.jwt;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;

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
    public void delete(HttpServletResponse response){
        ResponseCookie cookie = ResponseCookie
                .from(REFRESH_TOKEN_COOKIE_NAME, "")
                .httpOnly(true)   // JS로 토큰 읽지 못하게
                .secure(false)  // https 연결에서만 쿠키를 전송할지
                .sameSite("Lax")   // 다른 사이트에서 온 요청에 쿠키를 얼마나 보낼지 -> Lax: 일반적인 외부 사이트 post 요청에는 쿠키보내지 않음
                .path("/api/v1/auth")
                .maxAge(Duration.ZERO)  // 즉시 만료
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
