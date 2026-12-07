package com.example.demo.domain.collection.service;

import com.example.demo.domain.collection.dto.CollectionResponse;
import com.example.demo.domain.collection.repository.CollectionRepository;
import com.example.demo.domain.users.repository.UserRepository;
import com.example.demo.global.error.BusinessException;
import com.example.demo.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectionService {
    private final CollectionRepository collectionRepository;
    private final UserRepository userRepository;

    public List<CollectionResponse> getCollections(Long userId){
        userRepository.findById(userId)
                .orElseThrow(()-> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return collectionRepository.findByUserId(userId)
                .stream()
                .map(CollectionResponse::from)
                .toList();
    }
}
