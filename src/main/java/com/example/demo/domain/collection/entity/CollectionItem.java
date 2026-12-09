package com.example.demo.domain.collection.entity;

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

    @Column(nullable = false)
    private Integer quantity;

    @Column
    private String memo;

    private CollectionItem(
            User user,
            Product product,
            Integer quantity,
            String memo
    ){
        this.user = user;
        this.product = product;
        this.quantity = quantity;
        this.memo = memo;
    }

    public static CollectionItem create(
            User user,
            Product product,
            Integer quantity,
            String memo
    ){
        return new CollectionItem(user,product,quantity,memo);
    }
}
