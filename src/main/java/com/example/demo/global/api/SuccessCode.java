package com.example.demo.global.api;

import org.springframework.http.HttpStatus;


public interface SuccessCode {
    HttpStatus getHttpStatus();
    String getMessage();
}
