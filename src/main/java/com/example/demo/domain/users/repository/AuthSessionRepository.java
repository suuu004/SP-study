package com.example.demo.domain.users.repository;

import com.example.demo.domain.users.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AuthSessionRepository extends JpaRepository<AuthSession,Long> {
    Optional<AuthSession> findByRefreshTokenHash(String refreshTokenHash);  // RT 재발급 요청 시
    List<AuthSession> findAllByUser_IdAndRevokedAtIsNull(Long userId); // 내 로그인 기기 목록 -> 모든 기기 로그아웃 처리

    void deleteAllByUser_Id(Long userId);
}
