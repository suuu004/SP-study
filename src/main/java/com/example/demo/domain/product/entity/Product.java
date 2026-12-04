package com.example.demo.domain.product.entity;

import com.example.demo.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="product")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // 기본 생성자 자동 생성
public class Product extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="series_id", nullable = false)
    private ProductSeries series;

    @Column(nullable = false, length = 255)
    private String name;
    @Column
    private String description;
    @Enumerated(EnumType.STRING)  // DB에 문자열로 저장
    @Column(name="product_category", nullable = false)
    private ProductCategory productCategory;
    @Enumerated(EnumType.STRING)
    @Column(name="release_status")
    private ReleaseStatus releaseStatus;
    @Column(name="released_at")
    private LocalDateTime releasedAt;
    @Column(name="official_price")
    private BigDecimal officialPrice;
    @Column(name = "official_url", length = 2048)
    private String officialUrl;
    @Column(name = "main_image_url", length = 2048)
    private String mainImageUrl;

    public Product(
            ProductSeries series,
            String name,
            String description,
            ProductCategory productCategory,
            ReleaseStatus releaseStatus,
            LocalDateTime releasedAt,
            BigDecimal officialPrice,
            String officialUrl,
            String mainImageUrl
    ){
        this.series = series;
        this.name = name;
        this.description = description;
        this.productCategory = productCategory;
        this.releaseStatus = releaseStatus;
        this.releasedAt = releasedAt;
        this.officialPrice = officialPrice;
        this.officialUrl = officialUrl;
        this.mainImageUrl = mainImageUrl;
    }

}
