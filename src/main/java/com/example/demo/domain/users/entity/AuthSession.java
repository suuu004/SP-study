package com.example.demo.domain.users.entity;

import com.example.demo.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@Table(
        name="auth_session",
        uniqueConstraints = {
                @UniqueConstraint(
                        name="uk_auth_session_fresh_token_hash",
                        columnNames = "refresh_token_hash"
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthSession extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="user_id", nullable = false)
    private User user;

    @Column(name="refresh_token_hash", nullable = false, length = 255)
    private String refreshTokenHash;  // 해시값 저장

    @Column(name="expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "revoked_at")
    private Instant revokedAt;
    @Column(name = "last_used_at")
    private Instant lastUsedAt;
    @Column(name = "user_agent", length = 255)
    private String userAgent;

    private AuthSession(
            User user,
            String refreshTokenHash,
            Instant expiresAt,
            String userAgent
    ) {
        this.user = user;
        this.refreshTokenHash = refreshTokenHash;
        this.expiresAt = expiresAt;
        this.userAgent = userAgent;
    }

    public static AuthSession issue(
            User user,
            String refreshTokenHash,
            Instant expiresAt,
            String userAgent
    ){
        return new AuthSession(user, refreshTokenHash, expiresAt, userAgent);
    }
    public void revoke(){
        this.revokedAt = Instant.now();
    }
    public void updateLastUsedAt(){
        this.lastUsedAt = Instant.now();
    }

}
