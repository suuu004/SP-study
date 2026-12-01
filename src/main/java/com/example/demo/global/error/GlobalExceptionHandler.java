package com.example.demo.global.error;

import com.example.demo.global.api.ApiResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 예상치 못한 오류는 서버 로그에 남김
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. Service에서 던지는 비즈니스 예외 처리
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        return errorResponse(ex.getErrorCode());
    }

    // 2. @Valid가 붙은 요청 DTO 검증 실패 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<ApiResponse.FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toFieldError)
                .toList();
        return errorResponse(ErrorCode.INVALID_INPUT, fieldErrors);
    }

    // 3. @RequestParam, @PathVariable 등의 검증 실패 처리
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException ex) {
        List<ApiResponse.FieldError> fieldErrors = ex.getConstraintViolations()
                .stream()
                .map(this::toFieldError)
                .toList();
        return errorResponse(ErrorCode.INVALID_INPUT, fieldErrors);
    }

    // 4. 요청 파라미터 타입 불일치
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ApiResponse.FieldError fieldError = new ApiResponse.FieldError(ex.getName(), "요청 값의 형식이 올바르지 않습니다.");
        return errorResponse(ErrorCode.INVALID_TYPE, List.of(fieldError));
    }

    // 5. 필수 쿼리 파라미터가 아예 없는 경우
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        ApiResponse.FieldError fieldError = new ApiResponse.FieldError(ex.getParameterName(), "필수 요청 파라미터입니다.");
        return errorResponse(ErrorCode.MISSING_REQUEST_PARAMETER, List.of(fieldError));
    }

    // 6. JSON 자체가 깨졌거나 DTO로 변환할 수 없는 요청 처리
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        return errorResponse(ErrorCode.MALFORMED_REQUEST);
    }

    // 7. 지원하지 않는 HTTP 메서드 처리
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return errorResponse(ErrorCode.METHOD_NOT_ALLOWED);
    }

    // 8. 존재하지 않는 API 주소 처리
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException ex) {
        return errorResponse(ErrorCode.RESOURCE_NOT_FOUND);
    }

    // 그 외 예외 처리
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnExpectedException(Exception ex) {
        log.error("예상치 못한 에러", ex);
        return errorResponse(ErrorCode.INTERNAL_SERVER_ERROR);
    }

    // 필드 오류가 없는 일반적인 실패 응답 생성
    private ResponseEntity<ApiResponse<Void>> errorResponse(
            ErrorCode errorCode
    ) {
        ApiResponse.ErrorDetail error =
                ApiResponse.ErrorDetail.of(
                        errorCode.name(),
                        errorCode.getMessage()
                );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.failure(error));
    }

    // 필드별 오류가 있는 실패 응답 생성
    private ResponseEntity<ApiResponse<Void>> errorResponse(
            ErrorCode errorCode,
            List<ApiResponse.FieldError> fieldErrors
    ) {
        ApiResponse.ErrorDetail error = ApiResponse.ErrorDetail.of(
                errorCode.name(),
                errorCode.getMessage(),
                fieldErrors
        );
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiResponse.failure(error));
    }

    // 스프링의 FieldError 커스텀
    private ApiResponse.FieldError toFieldError(FieldError fieldError) {
        return new ApiResponse.FieldError(
                fieldError.getField(),
                fieldError.getDefaultMessage()
        );
    }

    // ConstraintViolation을 우리 API 응답 형식으로 반환
    private ApiResponse.FieldError toFieldError(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();

        String field = propertyPath.substring(propertyPath.lastIndexOf('.'+1));

        return new ApiResponse.FieldError(
                field,
                violation.getMessage()
        );
    }
}
