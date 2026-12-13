package com.example.demo.domain.product.code;

import com.example.demo.global.api.SuccessCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@Getter
public enum ProductSuccessCode implements SuccessCode {
    PRODUCT_RETREIVED(HttpStatus.OK, "상품이 성공적으로 조회되었습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
