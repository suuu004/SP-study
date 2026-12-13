package com.example.demo.domain.product.dto;

import com.example.demo.domain.product.entity.Product;
import com.example.demo.domain.product.entity.ProductCategory;
import com.example.demo.domain.product.entity.ProductSeries;
import com.example.demo.domain.product.entity.ReleaseStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long productId,
        String seriesName,
        String productName,
        ProductCategory productCategory,
        ReleaseStatus releaseStatus,
        LocalDateTime releasedAt,
        BigDecimal officialPrice,
        String mainImageUrl
) {
    public static ProductResponse from(Product product){
        ProductSeries series = product.getSeries();
        return new ProductResponse(
                product.getId(),
                series.getName(),
                product.getName(),
                product.getProductCategory(),
                product.getReleaseStatus(),
                product.getReleasedAt(),
                product.getOfficialPrice(),
                product.getMainImageUrl()
        );
    }
}
