package com.example.demo.global.api;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        ErrorDetail error
) {
    public static <T> ResponseEntity<ApiResponse<T>> success(SuccessCode successCode, T data) {  // 성공 응답 코드 이용
        ApiResponse<T> body = new ApiResponse<>(
                true,
                successCode.getMessage(),
                data,
                null
        );
        return ResponseEntity
                .status(successCode.getHttpStatus())
                .body(body);
    }

    public static <T> ResponseEntity<ApiResponse<T>> success(HttpStatus httpStatus, String message, T data) {  // 성공 응답 코드 이용
        ApiResponse<T> body = new ApiResponse<>(
                true,
                message,
                data,
                null
        );
        return ResponseEntity
                .status(httpStatus)
                .body(body);
    }

    public static <T> ApiResponse<T> failure(ErrorDetail error) {
        return new ApiResponse<>(false, null,null, error);
    }
    public record ErrorDetail(
            String code,
            String message,
            List<FieldError> fields
    ) {
        public static ErrorDetail of(String code, String message) {
            return new ErrorDetail(code, message, List.of());
        }
        public static ErrorDetail of(String code, String message, List<FieldError> fields) {
            return new ErrorDetail(code, message, List.copyOf(fields));
        }
    }
    public record FieldError(
            String field,
            String message
    ){}
}
