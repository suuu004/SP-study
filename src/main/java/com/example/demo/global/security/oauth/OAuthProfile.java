package com.example.demo.global.security.oauth;

// kakao, google, apple의 공통 응답

import com.example.demo.domain.users.entity.OAuthProvider;

import java.util.Map;

public record OAuthProfile(
        OAuthProvider provider,
        String providerSubject,
        String email,
        String nickname
) {
    public static OAuthProfile from(
            String registrationId,
            Map<String,Object> attributes
    ){
        OAuthProvider provider = OAuthProvider.from(registrationId);

        return switch(provider){
            case GOOGLE -> fromGoogle(attributes);
            case KAKAO -> fromKakao(attributes);
            case APPLE ->  throw new UnsupportedOperationException("아직 APPLE도 미구현");
        };
    }
    private static OAuthProfile fromGoogle(Map<String,Object> attributes){
        return new OAuthProfile(
                OAuthProvider.GOOGLE,
                requiredValue(attributes, "sub"),
                stringValue(attributes, "email"),
                stringValue(attributes, "name")
        );
    }

    private static OAuthProfile fromKakao(Map<String,Object> attributes){
        return new OAuthProfile(
                OAuthProvider.KAKAO,
                (String) attributes.get("sub"),
                (String) attributes.get("email"),
                (String) attributes.get("nickname")
        );
    }
    private static String requiredValue(Map<String,Object> attributes, String key){
        Object value = attributes.get(key);

        if(value == null){
            throw new IllegalArgumentException("OAuth 사용자의 필수 값이 없습니다"+ key);
        }
        return value.toString();
    }

    private static String stringValue(Map<String,Object> attributes, String key){
        Object value = attributes.get(key);
        return value == null ? null: value.toString();
    }
}
