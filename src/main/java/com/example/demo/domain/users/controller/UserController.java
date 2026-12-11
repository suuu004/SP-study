package com.example.demo.domain.users.controller;

import com.example.demo.domain.users.code.AuthSuccessCode;
import com.example.demo.domain.users.entity.User;
import com.example.demo.domain.users.service.UserService;
import com.example.demo.global.api.ApiResponse;
import com.example.demo.global.security.jwt.RefreshTokenCookieManager;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/users")
public class UserController {
    private final UserService userService;
    private final RefreshTokenCookieManager refreshTokenCookieManager;

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @AuthenticationPrincipal Jwt jwt,
            HttpServletResponse response
    ){
        Long userId = Long.valueOf(jwt.getSubject());
        userService.deleteUser(userId);
        refreshTokenCookieManager.delete(response);
        return ApiResponse.success(AuthSuccessCode.USER_DELETE_SUCCESS, null);
    }

}
