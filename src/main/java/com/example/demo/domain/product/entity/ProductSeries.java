package com.example.demo.domain.product.entity;

import com.example.demo.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name="product_series")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductSeries extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;
    @Column
    private String description;

    public ProductSeries(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
