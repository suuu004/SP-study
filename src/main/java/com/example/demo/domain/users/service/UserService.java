package com.example.demo.domain.users.service;

import com.example.demo.domain.collection.repository.CollectionRepository;
import com.example.demo.domain.users.repository.AuthSessionRepository;
import com.example.demo.domain.users.repository.OAuthAccountRepository;
import com.example.demo.domain.users.repository.UserRepository;
import com.example.demo.global.error.BusinessException;
import com.example.demo.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final OAuthAccountRepository oAuthAccountRepository;
    private final CollectionRepository collectionRepository;
    private final AuthSessionRepository authSessionRepository;

    // 회원 탈퇴 로직
    @Transactional
    public void deleteUser(Long userId){
        if(!userRepository.existsById(userId)){
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        authSessionRepository.deleteAllByUser_Id(userId);
        oAuthAccountRepository.deleteAllByUser_Id(userId);
        collectionRepository.deleteAllByUser_Id(userId);

        userRepository.deleteById(userId);
    }
}
