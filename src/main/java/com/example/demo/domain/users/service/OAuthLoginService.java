package com.example.demo.domain.users.service;

import com.example.demo.domain.users.entity.OAuthAccount;
import com.example.demo.domain.users.entity.User;
import com.example.demo.domain.users.repository.OAuthAccountRepository;
import com.example.demo.domain.users.repository.UserRepository;
import com.example.demo.global.security.oauth.OAuthProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OAuthLoginService {
    private final OAuthAccountRepository oAuthAccountRepository;
    private final UserRepository userRepository;

    @Transactional
    public User loginOrSignup(OAuthProfile profile){
        return oAuthAccountRepository
                .findByProviderAndProviderSubject(profile.provider(), profile.providerSubject())
                .map(OAuthAccount::getUser)
                .orElseGet(()-> createOAuthUser(profile));
    }

    private User createOAuthUser(OAuthProfile profile){
        User user = userRepository.save(
                User.createOAuthUser(profile.email(), createNickname(profile))
        );
        oAuthAccountRepository.save(
                new OAuthAccount(
                        user,
                        profile.provider(),
                        profile.providerSubject()
                )
        );
        return user;
    }

    private String createNickname(OAuthProfile profile){
        if(profile.nickname() != null && !profile.nickname().isBlank()){
            return profile.nickname();
        }
        return profile.provider().name().toLowerCase() + "-user";
    }

}
