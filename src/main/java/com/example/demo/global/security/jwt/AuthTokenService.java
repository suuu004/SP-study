package com.example.demo.global.security.jwt;

import com.example.demo.domain.users.entity.AuthSession;
import com.example.demo.domain.users.entity.User;
import com.example.demo.domain.users.repository.AuthSessionRepository;
import com.example.demo.global.error.BusinessException;
import com.example.demo.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class AuthTokenService {

    private static final int REFRESH_TOKEN_BYTE_LENGTH = 32;

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final AuthSessionRepository authSessionRepository;

    private final SecureRandom secureRandom = new SecureRandom();  //  256비트 이상 난수 생성 위해

    @Transactional
    public TokenPair issue(User user, String userAgent){  // 로그인 성공 시 토큰 발급
        Instant now = Instant.now();
        AccessToken accessToken = jwtTokenProvider.createAccessToken(user); // access 발급

        String refreshToken = generateRefreshToken();  // refresh 발급
        AuthSession authSession = AuthSession.issue(
                user,
                hash(refreshToken),   // 랜덤으로 생성된 refresh의 해시값 저장
                now.plus(jwtProperties.refreshTokenExpiration()),
                userAgent
        );

        authSessionRepository.save(authSession);
        return new TokenPair(accessToken, refreshToken);
    }
    @Transactional
    public TokenPair reissue(String refreshToken, String userAgent){   // access 만료 후 재발급
        Instant now = Instant.now();
        AuthSession authSession = authSessionRepository
                .findByRefreshTokenHash(hash(refreshToken))  // 쿠킬 받은 원본 refresh 검증
                .orElseThrow(()-> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));
        if(authSession.isRevoked() || authSession.isExpired(now)){
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        authSession.revoke(now); // 기존 refresh 토큰 재사용 방지
        return issue(authSession.getUser(), userAgent);  // 새 access + refresh 토큰
    }
    private String generateRefreshToken(){  // refresh 토큰 발급
        byte[] randomBytes = new byte[REFRESH_TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(randomBytes); // 랜덤으로 생성

        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
    private String hash(String value){  // 해시화
        try{
            byte[] hashBytes = MessageDigest
                    .getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (Exception ex){
            throw new IllegalStateException("Refresh Token 해시에 실패했습니다.",ex);
        }
    }
}
