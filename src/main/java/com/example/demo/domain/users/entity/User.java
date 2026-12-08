package com.example.demo.domain.users.entity;

import com.example.demo.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name="users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Column(nullable = false, unique = true, length = 255)
    private String email;
    @Column(nullable = false, length = 50)
    private String nickname;
    @Column(name="password_hash", length = 255)
    private String passwordHash;

    private User(String email, String nickname, String passwordHash) {
        this.email = email;
        this.nickname = nickname;
        this.passwordHash = passwordHash;
    }

    public static User createOAuthUser(String email, String nickname) {  // oauth를 통해 계정 생성할 때 사용
        return new User(email, nickname, null);
    }

    public static User createLocalUser(String email, String nickname, String encodedPassword) {
        return new User(email, nickname, encodedPassword);
    }
}
