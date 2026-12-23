package com.example.demo.domain.collection.service;

import com.example.demo.domain.collection.dto.CollectionCreateRequest;
import com.example.demo.domain.collection.dto.CollectionCreateResponse;
import com.example.demo.domain.collection.dto.CollectionResponse;
import com.example.demo.domain.collection.entity.CollectionItem;
import com.example.demo.domain.collection.repository.CollectionRepository;
import com.example.demo.domain.product.entity.Product;
import com.example.demo.domain.product.repository.ProductRepository;
import com.example.demo.domain.users.entity.User;
import com.example.demo.domain.users.repository.UserRepository;
import com.example.demo.global.error.BusinessException;
import com.example.demo.global.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class CollectionService {
    private final CollectionRepository collectionRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public List<CollectionResponse> getCollections(Long userId){
        userRepository.findById(userId)
                .orElseThrow(()-> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return collectionRepository.findByUserId(userId)
                .stream()
                .map(CollectionResponse::from)
                .toList();
    }

    public CollectionCreateResponse createCollection(Long userId, CollectionCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(()-> new BusinessException(ErrorCode.USER_NOT_FOUND));
        if(collectionRepository.existsByUserIdAndProductId(userId, request.productId())){
            throw new BusinessException(ErrorCode.COLLECTION_ARLEADY_EXISTS);  // 이후 그냥 quantity를 +1하는 로직으로 바꿀수도
        }
        Product product = productRepository.findById(request.productId())
                .orElseThrow(()-> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        CollectionItem collectionItem = CollectionItem.create(user, product, request.quantity(), request.memo());
        CollectionItem savedCollectionItem = collectionRepository.save(collectionItem);
        return new CollectionCreateResponse(savedCollectionItem.getId());
    }
}
