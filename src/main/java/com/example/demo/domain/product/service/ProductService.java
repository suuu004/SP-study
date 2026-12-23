package com.example.demo.domain.product.service;

import com.example.demo.domain.product.dto.ProductResponse;
import com.example.demo.domain.product.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts(){
        return productRepository.findAllWithSeries()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }
}
