package com.example.demo.domain.collection.dto;

import com.example.demo.domain.collection.entity.CollectionItem;

public record CollectionResponse(
        Long collectionItemId,
        Long productId,
        String productName,
        String mainImageUrl,
        String seriesName,
        Integer quantity,
        String memo
){
    public static CollectionResponse from(CollectionItem collectionItem) {
        return new CollectionResponse(
                collectionItem.getId(),
                collectionItem.getProduct().getId(),
                collectionItem.getProduct().getName(),
                collectionItem.getProduct().getMainImageUrl(),
                collectionItem.getProduct().getSeries().getName(),
                collectionItem.getQuantity(),
                collectionItem.getMemo()
        );
    }
}
