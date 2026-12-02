package com.example.demo.global.error;

import com.example.demo.global.api.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void businessExceptionReturnsNotFoundResponse(){
        // given
        BusinessException ex = new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);

        // when
        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleBusiness(ex);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isFalse();
        assertThat(response.getBody().data()).isNull();
        assertThat(response.getBody().error().code()).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(response.getBody().error().message()).isEqualTo("요청한 리소스를 찾을 수 없습니다.");
    }
}
