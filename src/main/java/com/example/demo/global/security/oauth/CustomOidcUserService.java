package com.example.demo.global.security.oauth;

import com.example.demo.domain.users.service.OAuthLoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {
    private final OAuthLoginService oauthLoginService;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest){
        OidcUser oidcUser = super.loadUser(userRequest); // Spring Security가 ID Token 검증하고, 사용자 정보 가져옴

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        OAuthProfile profile = OAuthProfile.from(registrationId, oidcUser.getClaims());
        oauthLoginService.loginOrSignup(profile);

        return oidcUser;
    }
}
