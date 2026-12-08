package com.example.demo.domain.users.entity;

import java.util.Locale;

public enum OAuthProvider {
    GOOGLE,
    KAKAO,
    APPLE;

    public static OAuthProvider from(String registrationId){  // 문자열 -> enum
        return OAuthProvider.valueOf(registrationId.toUpperCase(Locale.ROOT));
    }
}
