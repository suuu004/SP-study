package com.example.demo.domain.product.controller;

import com.example.demo.domain.product.code.ProductSuccessCode;
import com.example.demo.domain.product.dto.ProductResponse;
import com.example.demo.domain.product.service.ProductService;
import com.example.demo.global.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProducts(){
        List<ProductResponse> response = productService.getProducts();
        return ApiResponse.success(ProductSuccessCode.PRODUCT_RETREIVED, response);
    }
}
