package com.example.demo.health;

import com.example.demo.global.api.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {
    @GetMapping
    public ResponseEntity<ApiResponse<HealthResponse>> health(){
        return ApiResponse.success(HttpStatus.OK, "헬스체크 성공", new HealthResponse("UP"));
    }
}
