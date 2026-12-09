package com.example.demo.domain.users.success;

import com.example.demo.global.api.SuccessCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AuthSuccessCode implements SuccessCode {
    TOKEN_REISSUE_SUCCESS(HttpStatus.OK, "성공적으로 토큰을 재발급했습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
