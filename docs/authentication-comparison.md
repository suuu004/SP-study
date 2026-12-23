# 인증 방식 비교와 개선 기록

> 작성 기준: 현재 Goodscope 구현과 `Bukku-Server`의 `auth` 모듈을 비교한 문서이다.
> 
> 목적은 “어느 구현이 무조건 더 좋은가”를 판단하는 것이 아니라, **클라이언트 종류와 보안 요구에 맞는 선택**을 이해하는 것이다.

## 1. 한눈에 보는 결론

| 항목 | Goodscope | Bukku |
| --- | --- | --- |
| 주 대상 | 브라우저 기반 웹 서비스 | 모바일 앱/네이티브 클라이언트에 자연스러운 API 구조 |
| 소셜 로그인 시작 | 백엔드 URL로 이동: `/oauth2/authorization/{provider}` | 앱이 provider SDK 로그인 후 `/api/v1/auth/login` 호출 |
| 백엔드가 처음 받는 값 | OAuth callback의 authorization code | 클라이언트가 전달한 provider `idToken` |
| provider ID 검증 | Spring Security OAuth2 Client가 흐름에서 처리 | `OidcJwtDecoder`가 JWK 공개키·issuer·audience를 직접 검증 |
| 자체 access token | RS256 JWT | HMAC JWT |
| 자체 refresh token | 랜덤 문자열(opaque) + DB 해시 | JWT refresh token + Redis 해시 |
| refresh 전달 | HttpOnly Cookie | JSON body/response |
| 재발급 | DB `auth_session`을 폐기하고 새 session 생성 | Redis의 기존 token 해시 삭제 후 새 token 저장 |
| 로그아웃 즉시 access 차단 | 아직 미구현 | access token을 Redis blacklist에 남김 |

## 2. Goodscope 인증 흐름

### 2.1 소셜 로그인

```text
브라우저
  → GET /oauth2/authorization/google 또는 kakao
  → Google/Kakao 로그인 및 동의
  → /login/oauth2/code/{provider} callback
  → CustomOidcUserService: provider 프로필을 OAuthProfile로 정규화
  → OAuthLoginService: users / oauth_account 조회 또는 생성
  → OAuth2LoginSuccessHandler: 우리 토큰과 refresh session 생성
  → refresh_token HttpOnly Cookie 설정
  → 프론트 진입 주소로 redirect
```

`oauth_account`의 `(provider, provider_subject)`는 provider 내부의 안정적인 사용자 식별자(`sub`)를 저장한다. 이메일은 provider 정책이나 동의 여부에 따라 없거나 바뀔 수 있으므로 로그인 식별 기준으로 쓰지 않는다.

### 2.2 우리 서비스 토큰

```text
Access Token
  - RS256 JWT
  - subject = Goodscope userId
  - 짧은 만료 시간
  - Authorization: Bearer {accessToken}

Refresh Token
  - 256비트 난수 기반 opaque 문자열
  - 원문은 HttpOnly Cookie에만 존재
  - DB auth_session에는 SHA-256 해시만 저장
  - 만료/폐기/기기 정보(user agent) 관리
```

```text
POST /api/v1/auth/reissue
  → 브라우저가 refresh_token Cookie를 자동 전송
  → 서버가 원문을 해시해 auth_session 검색
  → 만료/폐기 여부 검사
  → 기존 session revoke
  → 새 access token + 새 refresh token 발급
  → 새 refresh token Cookie로 교체
```

### 2.3 보호 API 인증

`SecurityConfig`의 `oauth2ResourceServer().jwt()`가 Bearer access token을 검증한다.

```text
Authorization: Bearer {accessToken}
  → JWT 서명·issuer·만료 검증
  → SecurityContext에 Jwt 저장
  → Controller에서 @AuthenticationPrincipal Jwt jwt 사용
  → Long userId = Long.valueOf(jwt.getSubject())
```

## 3. Bukku 인증 흐름

Bukku는 백엔드가 provider 로그인 화면으로 redirect하지 않는다. 앱이 Apple/Google SDK 로그인까지 수행하고, 얻은 `idToken`을 API body로 전달한다.

```text
모바일 앱
  → Apple/Google SDK 로그인
  → provider idToken 획득
  → POST /api/v1/auth/login
       { provider, idToken, authorizationCode?, termsAgreed? }
  → OidcJwtDecoder: provider JWK로 idToken 검증
  → sub(oauthId), email 추출
  → UserService: (oauthProvider, oauthId)로 기존 회원 조회/신규 생성
  → Bukku access/refresh JWT 발급
  → TokenResponse JSON 반환
```

### 3.1 Bukku의 Apple 예외 처리

Apple 신규 로그인에는 authorization code가 추가로 필요할 수 있다.

```text
Apple authorization code
  → Apple token endpoint 교환
  → Apple refresh token + idToken 수신
  → 새 idToken의 sub가 최초 사용자 sub와 같은지 재검증
  → provider용 Apple refresh token을 UserOAuthCredential에 저장
```

이 Apple refresh token은 **Bukku API 재발급용 refresh token과 다른 것**이다. 전자는 Apple 연결 관리/연결 해제 등에 쓰는 provider token이고, 후자는 Bukku 서비스 API 인증에 쓰는 자체 token이다.

### 3.2 Bukku의 자체 token 처리

```text
access/refresh JWT 발급
  → refresh JWT 원문을 해시하여 Redis에 TTL과 함께 저장
  → reissue 시 Redis 값 삭제 성공 여부로 일회성 사용 보장
  → 새 access + refresh JWT 발급 및 Redis 저장
```

로그아웃 시에는 refresh token을 Redis에서 제거하고, 아직 만료되지 않은 access token은 남은 TTL 동안 blacklist에 둔다. 따라서 로그아웃 직후에도 access token을 사용할 수 없게 한다.

## 4. 왜 구조가 다른가?

| 상황 | 더 자연스러운 선택 |
| --- | --- |
| 서버 렌더링/브라우저 OAuth redirect | Goodscope처럼 서버 주도 OAuth2 Client |
| iOS/Android 앱이 provider SDK를 사용 | Bukku처럼 앱이 idToken을 백엔드에 전달 |
| 브라우저에서 refresh token 보호 | HttpOnly Cookie |
| 네이티브 앱에서 refresh token 보호 | OS secure storage(Keychain/Keystore) + JSON 전달 |

브라우저 환경에서 Bukku처럼 refresh token을 JSON으로 전달하고 JavaScript 저장소에 오래 보관하면 XSS 위험이 커질 수 있다. 반대로 네이티브 앱에는 Cookie보다 OS 보안 저장소가 더 자연스럽다.

## 5. Goodscope 현재 상태

- [x] Google OIDC 로그인
- [x] Kakao OIDC 로그인
- [x] provider + provider subject 기반 회원 식별
- [x] 신규 OAuth 회원 생성
- [x] RS256 access token 발급/검증
- [x] opaque refresh token, 해시 DB 저장, rotation
- [x] HttpOnly refresh cookie
- [x] `POST /api/v1/auth/reissue`
- [x] Bearer access token으로 보호 API 인증
- [ ] 로그아웃 API
- [ ] 소셜 provider 연결 해제(Kakao unlink 등)
- [ ] Apple 로그인
- [ ] 이메일/비밀번호 회원가입·로그인
- [ ] access token 즉시 무효화 정책

## 6. Goodscope 개선 우선순위

### P0 — 현재 구현을 깔끔하게 마무리

#### 1) 첫 소셜 로그인 때 access token이 버려지는 문제

현재 `OAuth2LoginSuccessHandler`는 `AuthTokenService.issue()`로 access와 refresh를 모두 생성하지만, refresh만 Cookie로 전달하고 access token은 응답에 포함하지 않는다.

```text
현재
소셜 로그인 → access + refresh 생성 → access 미전달 → redirect
프론트 → /reissue → 새 access + 새 refresh 생성
```

권장 방향:

```text
소셜 로그인 성공 handler
→ refresh session + Cookie만 생성

프론트 진입 후 /reissue
→ 최초 access token 생성 + refresh rotation
```

이렇게 하면 버려지는 첫 access token과 불필요한 첫 rotation을 없앨 수 있다. access token을 redirect URL query string에 넣는 방식은 브라우저 기록/로그/Referer에 남을 수 있으므로 사용하지 않는다.

#### 2) 중복 회원 조회 제거

현재 `CustomOidcUserService`와 `OAuth2LoginSuccessHandler`가 모두 `OAuthLoginService.loginOrSignup()`을 호출한다. 중복 가입은 막히지만 DB 조회가 한 번 더 일어난다.

둘 중 한 곳에서만 회원 조회·생성을 담당하도록 정리한다. 일반적으로는 user service에서 회원을 만든 뒤, success handler는 이미 인증된 사용자 정보를 받아 토큰 발급만 담당하게 두는 편이 역할이 분명하다.

### P1 — 세션·탈퇴·로그아웃 보강

#### 3) refresh token 재사용 감지와 동시 재발급

현재는 이전 refresh session을 `revokedAt`으로 표시하므로 기본적인 rotation은 된다. 다만 거의 동시에 같은 refresh token으로 두 번 요청하면 두 요청이 모두 폐기 전 상태를 읽을 가능성을 검토해야 한다.

개선 선택지:

- DB row에 비관적 락을 걸고 재발급 처리
- 조건부 update로 아직 폐기되지 않은 session 하나만 revoke
- token family / replacedBySession 정보를 도입하고, 재사용이 감지되면 해당 family 전체 폐기

#### 4) 로그아웃 API

로그아웃 시에는 다음을 수행한다.

```text
현재 refresh session revoke 또는 삭제
→ refresh_token Cookie 즉시 만료
→ access token은 짧은 만료를 기다리거나, 즉시 차단 요구가 있으면 blacklist/token version 적용
```

#### 5) 회원 탈퇴의 provider 연결 해제

로컬 DB의 `auth_session`, `oauth_account`, `collection_item`, `users` 정리는 필요하다. 카카오 로그인 회원의 서비스 탈퇴는 provider 연결 해제 API까지 호출하는 정책을 추가로 결정한다.

현재는 provider access token을 보관하지 않으므로, provider unlink를 구현하려면 provider 정책에 맞는 권한(예: 서버 전용 Admin Key)과 별도 보안 관리가 필요하다.

### P2 — 운영 환경 대비

#### 6) Cookie 환경 분리

현재 `.secure(false)`는 로컬 HTTP 개발용이다.

```text
local: secure=false, localhost
prod : secure=true, HTTPS
```

profile별 설정으로 분리하고, 운영 키/도메인을 코드에 넣지 않는다.

#### 7) CSRF와 CORS 정책

현재 `/api/v1/auth/reissue`는 CSRF 예외다. 같은 origin 개발에서는 단순하지만, 프론트와 API 도메인이 분리되거나 `SameSite=None` Cookie가 필요해지면 Origin 검증 또는 CSRF token 전략을 설계해야 한다.

Bearer access token만 보내는 일반 API와, Cookie가 자동 전송되는 refresh endpoint는 위협 모델이 다르다는 점을 구분한다.

#### 8) 탈퇴 후 access token 정책

JWT access token은 서명과 만료만 검증하면 사용자 DB 삭제 후에도 만료 전까지 통과할 수 있다. “탈퇴 즉시 모든 요청 차단”이 요구되면 다음 중 하나를 적용한다.

- 인증 필터에서 사용자 존재/상태 확인
- 사용자 `tokenVersion` claim 비교
- access token blacklist

트래픽과 즉시성 요구가 낮은 MVP라면 짧은 access token 만료 시간부터 유지해도 된다.

## 7. Bukku에서 배울 점

- provider `idToken`은 반드시 provider JWK, issuer, audience까지 검증한다.
- 사용자 식별은 이메일보다 `(provider, sub)` 조합을 우선한다.
- refresh rotation은 서버 저장소(Redis/DB)의 단일 사용 상태와 결합한다.
- 로그아웃 시 access token blacklist로 즉시 차단할 수 있다.
- Apple의 provider refresh token과 서비스 자체 refresh token을 구분한다.

## 8. Goodscope에서 유지할 좋은 선택

- 웹 환경에서 refresh token을 HttpOnly Cookie에 두는 구조
- refresh token 원문이 아니라 해시만 DB에 저장하는 구조
- RSA 공개키/개인키 분리로 access token 검증을 분리 가능한 구조
- OAuth account와 User를 분리해 하나의 사용자에게 여러 provider 연결을 확장할 수 있는 구조
- `AuthSession`에 만료·폐기·기기 정보를 둔 구조

## 9. 다음 구현 체크리스트

1. `POST /api/v1/auth/logout` 구현: refresh session revoke + cookie 삭제
2. 회원 탈퇴 통합 테스트: 자식 데이터 삭제, refresh 재발급 실패 확인
3. OAuth 로그인 성공 handler의 중복 회원 조회 제거
4. 첫 로그인 token 발급 흐름 정리
5. Kakao unlink 정책 및 구현 여부 결정
6. 운영 profile의 secure cookie, CORS, CSRF 정책 설계
7. 필요 시 이메일/비밀번호 로그인 추가

