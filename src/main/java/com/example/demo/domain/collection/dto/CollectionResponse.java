package com.example.demo.domain.collection.dto;

import com.example.demo.domain.product.dto.ProductResponse;
import com.example.demo.domain.product.dto.SeriesResponse;

public record MyCollectionResponse(
        String memo,
        Integer quantity,
        SeriesResponse series,
        ProductResponse productResponse
){}
