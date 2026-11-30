# SP-study

Spring Boot를 학습하며, 단순 CRUD를 넘어 실무 수준의 백엔드 서비스를 설계·구현·테스트·운영하는 과정을 기록하는 레포지토리입니다.

## 목표

팀 업무관리 SaaS를 구현하며 Spring Boot 백엔드 개발의 전 과정을 경험합니다.

- 요구사항을 API와 DB 설계로 구체화하기
- 유지보수하기 좋은 계층·도메인 구조 설계하기
- 인증·인가와 데이터 보안 구현하기
- 테스트 가능한 코드 작성하기
- Docker, CI/CD, 모니터링을 포함한 운영 환경 구성하기
- 설계 결정과 트러블슈팅 과정을 문서화하기

## 최종 프로젝트: Taskflow

조직과 팀이 프로젝트 및 업무를 관리할 수 있는 멀티 테넌트형 업무관리 서비스입니다.

### 핵심 기능

- 회원가입, 로그인, 토큰 재발급
- 조직 생성 및 팀원 초대
- 역할 기반 권한 관리 (`OWNER`, `ADMIN`, `MEMBER`)
- 프로젝트·태스크 생성, 수정, 삭제
- 태스크 상태·담당자·마감일 관리
- 댓글, 멘션, 첨부파일
- 조건 검색, 정렬, 페이징
- 알림 및 활동 이력
- 감사 로그와 운영 모니터링

## 기술 스택

- Java 21
- Spring Boot 3.x
- Gradle Kotlin DSL
- Spring Web / Validation / Data JPA / Security
- PostgreSQL
- Redis
- Flyway
- Testcontainers
- Docker / Docker Compose
- GitHub Actions
- Prometheus / Grafana
- Kafka 또는 RabbitMQ

## 학습 로드맵

| 기간 | 주제 | 목표 |
|---|---|---|
| 1주차 | 프로젝트 기반 | Spring Boot, Gradle, REST API, Git, Health Check |
| 2주차 | 데이터 모델링 | ERD, JPA 엔티티, 연관관계, CRUD |
| 3주차 | API 구조 | DTO, 계층 분리, 예외 처리, 공통 응답 |
| 4주차 | 조회 기능 | 검증, 페이징, 정렬, 검색 |
| 5–6주차 | 인증·인가 | Spring Security, JWT, 역할 기반 접근 제어 |
| 7주차 | 도메인 규칙 | 트랜잭션, 상태 전이, 동시성 제어 |
| 8주차 | 테스트 | 단위 테스트, 통합 테스트, Testcontainers |
| 9주차 | 파일 처리 | 첨부파일, 접근 제어, 외부 스토리지 |
| 10주차 | Redis | 캐시, 토큰 저장, 분산 락 |
| 11–12주차 | 비동기 처리 | 도메인 이벤트, 메시지 큐, 알림 |
| 13주차 | 관측성 | Actuator, 구조화 로그, 메트릭, 트레이싱 |
| 14주차 | 배포 | Docker, 환경 분리, CI/CD |
| 15주차 | 품질 개선 | 성능 최적화, 인덱스, 부하 테스트, 보안 |
| 16주차 | 마무리 | 리팩터링, ADR, 운영·API 문서화 |

## 학습 원칙

각 기능은 아래 순서로 진행합니다.

1. 요구사항 정의
2. API 계약과 데이터 모델 설계
3. 구현
4. 테스트 작성
5. 경계 조건·실패 시나리오 점검
6. 설계 이유와 트레이드오프 기록

새 기술을 도입할 때는 “많이 사용한다”는 이유만으로 선택하지 않습니다. 프로젝트 요구사항, 운영 비용, 대안과의 차이를 검토하고 결정 근거를 문서로 남깁니다.

## 진행 기록

- [ ] Week 1 — 개발 환경 및 프로젝트 초기화
- [ ] Week 2 — 사용자·조직·프로젝트 데이터 모델링
- [ ] Week 3 — 공통 API 응답 및 예외 처리
- [ ] Week 4 — 태스크 조회·검색 API
- [ ] Week 5–6 — 인증·인가
- [ ] Week 7 — 도메인 규칙과 동시성
- [ ] Week 8 — 테스트 자동화
- [ ] Week 9–16 — 확장 기능 및 운영 환경

## 실행 방법

추후 작성 예정입니다.

## 문서

- [Architecture Decision Records](./docs/adr)
- [API Documentation](./docs/api)
- [Troubleshooting](./docs/troubleshooting)
