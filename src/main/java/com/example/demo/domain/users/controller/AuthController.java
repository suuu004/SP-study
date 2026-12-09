package com.example.demo.domain.users.controller;

import com.example.demo.domain.users.dto.AccessTokenResponse;
import com.example.demo.domain.users.success.AuthSuccessCode;
import com.example.demo.global.api.ApiResponse;
import com.example.demo.global.error.BusinessException;
import com.example.demo.global.error.ErrorCode;
import com.example.demo.global.security.jwt.AuthTokenService;
import com.example.demo.global.security.jwt.RefreshTokenCookieManager;
import com.example.demo.global.security.jwt.TokenPair;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthTokenService authTokenService;
    private final RefreshTokenCookieManager refreshTokenCookieManager;

    @PostMapping("/reissue")
    public ResponseEntity<ApiResponse<AccessTokenResponse>> reissue(
            @CookieValue(
                    name = "refresh_token",
                    required = false
            ) String refreshToken,
            HttpServletRequest request,
            HttpServletResponse response
    ){
        if(refreshToken == null || refreshToken.isBlank()){
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        TokenPair tokenPair = authTokenService.reissue(refreshToken, request.getHeader("User-Agent"));
        refreshTokenCookieManager.add(response, tokenPair.refreshToken());
        return ApiResponse.success(AuthSuccessCode.TOKEN_REISSUE_SUCCESS, AccessTokenResponse.from(tokenPair.accessToken()));
    }
}
