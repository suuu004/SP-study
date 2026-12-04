package com.example.demo.domain.collection.entity;

import com.example.demo.domain.product.entity.CollectionVisibility;
import com.example.demo.domain.product.entity.Product;
import com.example.demo.domain.users.entity.User;
import com.example.demo.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(
        name="collection_item",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_collection_item_user_product",
                        columnNames = {"user_id","product_id"}
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CollectionItem extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="product_id",nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CollectionVisibility visibility;

    public CollectionItem(
            User user,
            Product product,
            CollectionVisibility visibility
    ){
        this.user = user;
        this.product = product;
        this.visibility = visibility;
    }
}
