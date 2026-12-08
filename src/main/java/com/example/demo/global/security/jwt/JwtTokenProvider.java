package com.example.demo.global.security.jwt;

import com.example.demo.domain.users.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;

// Access Token 생성 & 검증
@Service
@RequiredArgsConstructor
public class JwtTokenProvider {
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final JwtProperties jwtProperties;

    public AccessToken createAccessToken(User user) {  // access 발급
        Instant now = Instant.now();
        Instant expiresAt = now.plus(jwtProperties.accessTokenExpiration());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.getId().toString())
                .claim("token_type", "access")
                .build();

        String tokenValue = jwtEncoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();

        return new AccessToken(tokenValue, expiresAt);
    }

    public Long getUserIdFromToken(String accessToken) {
        Jwt jwt = jwtDecoder.decode(accessToken);
        validateAccessToken(jwt);
        return Long.valueOf(jwt.getSubject());
    }

    private void validateAccessToken(Jwt jwt) {
        String tokenType = jwt.getClaimAsString("token_type");

        if(!"access".equals(tokenType)) {
            throw new JwtException("access 토큰이 아닙니다.");
        }
    }
}
