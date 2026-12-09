package com.example.demo.domain.collection.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CollectionCreateRequest(
        @NotNull @Positive Long productId,
        @NotNull @Positive Integer quantity,
        @Size(max = 1000) String memo
) {
}
