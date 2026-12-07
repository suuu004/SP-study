package com.example.demo.domain.collection.success;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SuccessCode {
    COLLECTION_RETRIEVED(HttpStatus.OK , "컬렉션이 성공적으로 조회되었습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
