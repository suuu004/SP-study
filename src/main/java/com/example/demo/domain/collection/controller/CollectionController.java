package com.example.demo.domain.collection.controller;

import com.example.demo.domain.collection.dto.CollectionCreateRequest;
import com.example.demo.domain.collection.dto.CollectionCreateResponse;
import com.example.demo.domain.collection.dto.CollectionResponse;
import com.example.demo.domain.collection.service.CollectionService;
import com.example.demo.domain.collection.success.CollectionSuccessCode;
import com.example.demo.global.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class CollectionController {
    private final CollectionService collectionService;

    @GetMapping("/users/{userId}/collections")
    public ResponseEntity<ApiResponse<List<CollectionResponse>>> getCollection(
            @Positive @PathVariable Long userId
    ){
        List<CollectionResponse> response = collectionService.getCollections(userId);
        return ApiResponse.success(CollectionSuccessCode.COLLECTION_RETRIEVED, response);
    }

    @Transactional
    @PostMapping("/collections")
    public ResponseEntity<ApiResponse<CollectionCreateResponse>> createCollection(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CollectionCreateRequest request
    ){
        Long userId = Long.valueOf(jwt.getSubject());
        CollectionCreateResponse reponse = collectionService.createCollection(userId, request);
        return ApiResponse.success(CollectionSuccessCode.COLLECTION_CREATED, reponse);
    }
}
