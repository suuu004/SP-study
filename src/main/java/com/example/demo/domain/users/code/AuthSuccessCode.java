package com.example.demo.domain.users.code;

import com.example.demo.global.api.SuccessCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AuthSuccessCode implements SuccessCode {
    TOKEN_REISSUE_SUCCESS(HttpStatus.OK, "성공적으로 토큰을 재발급했습니다."),
    USER_DELETE_SUCCESS(HttpStatus.OK, "성공적으로 회원탈퇴가 되었습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
