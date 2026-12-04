package com.example.demo.global.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.Instant;

@Getter
@MappedSuperclass // 이 클래스는 다른 엔티티가 상속해서 컬럼만 상속받음
@EntityListeners(AuditingEntityListener.class)  // 엔티티 저장, 수정 이벤트 감지해서 생성+ 수정 시간을 자동으로 채움
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name="created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name="updated_at", nullable = false)
    private Instant updatedAt;
}
