package com.example.demo.domain.collection.controller;

import com.example.demo.domain.collection.dto.CollectionResponse;
import com.example.demo.domain.collection.service.CollectionService;
import com.example.demo.domain.collection.success.CollectionSuccessCode;
import com.example.demo.global.api.ApiResponse;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class CollectionController {
    private final CollectionService collectionService;

    @GetMapping("/{userId}/collections")
    public ResponseEntity<ApiResponse<List<CollectionResponse>>> getCollection(
            @Positive @PathVariable Long userId
    ){
        List<CollectionResponse> response = collectionService.getCollections(userId);
        return ApiResponse.success(CollectionSuccessCode.COLLECTION_RETRIEVED, response);
    }
}
