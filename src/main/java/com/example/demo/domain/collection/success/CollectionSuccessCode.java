package com.example.demo.domain.collection.success;

import com.example.demo.global.api.SuccessCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CollectionSuccessCode implements SuccessCode {
    COLLECTION_RETRIEVED(HttpStatus.OK , "컬렉션이 성공적으로 조회되었습니다."),
    COLLECTION_CREATED(HttpStatus.CREATED, "컬렉션이 성공적으로 등록되었습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
