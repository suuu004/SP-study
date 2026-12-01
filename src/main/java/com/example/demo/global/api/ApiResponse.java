package com.example.demo.global.api;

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
    public record ErrorDetail(String code, String message) {
        public static ErrorDetail of(String code, String message) {
            return new ErrorDetail(code, message);
        }
    }
}
