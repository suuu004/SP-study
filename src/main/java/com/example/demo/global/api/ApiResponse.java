package com.example.demo.global.api;

import org.springframework.validation.FieldError;

import java.util.List;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        ErrorDetail error
) {
    public static <T> ApiResponse<T> success(String message, T data) {  // 성공 응답
        return new ApiResponse<>(true, message, data, null);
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
