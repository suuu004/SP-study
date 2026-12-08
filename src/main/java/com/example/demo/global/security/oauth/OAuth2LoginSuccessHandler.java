package com.example.demo.global.security.oauth;

import com.example.demo.domain.users.entity.User;
import com.example.demo.domain.users.service.OAuthLoginService;
import com.example.demo.global.security.jwt.AuthTokenService;
import com.example.demo.global.security.jwt.JwtProperties;
import com.example.demo.global.security.jwt.TokenPair;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    // 로그인 성공 후 어디로 보낼지 결정하는 class - 소셜 로그인 & DB 저장 끝난 이후
    private final OAuthLoginService oAuthLoginService;
    private final AuthTokenService authTokenService;
    private final JwtProperties jwtProperties;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;  // oauth 인증 정보 꺼내기
        String registrationId = oauthToken.getAuthorizedClientRegistrationId();  // 정보 타입 변환
        OAuth2User oAuth2User = oauthToken.getPrincipal();
        OAuthProfile profile = OAuthProfile.from(registrationId, oAuth2User.getAttributes());

        // 기존 계정을 다시 조회해서 우리 서비스의 유저를 확보함 - 중복 가입은 ㄴㄴ -> 하지만 같은 조회 반복됨 => 이후 추가 수정 필요
        User user = oAuthLoginService.loginOrSignup(profile);
        TokenPair tokenPair = authTokenService.issue(user, request.getHeader("User-Agent")); // 토큰 발급

        addRefreshTokenCookie(response, tokenPair.refreshToken());   // Refresh 토큰을 HttpOnly cookie로 전달
        getRedirectStrategy().sendRedirect(request, response, "/api/v1/health");  // 일단 임시로 보냄
    }
    private void addRefreshTokenCookie(
            HttpServletResponse response,
            String refreshToken
    ){
        ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(false)  // 로컬 http 개발용 -> 운영 https에서는 true
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(jwtProperties.refreshTokenExpiration())
                .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );
    }
}
