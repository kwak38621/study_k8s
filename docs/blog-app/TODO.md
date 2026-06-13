# blog-app — 진행 체크리스트

> 세션이 바뀌어도 이 파일을 보고 진행 상황 파악.
> 설계/가이드 전문은 [README.md](README.md) 참조.

**현재 진행 단계**: ✅ 로드맵 전 단계 완주 + 디자인개편·Redis·검색·Helm·대댓글·이미지업로드까지 완료.
다음 후보: ① 오늘 기능 k8s/compose 재배포(이미지 재빌드 후 helm upgrade) ② 새 기능(프로필 수정/알림/북마크) ③ 운영(CI·CD/모니터링/GitOps)

> **다음 세션 시작 (dev 재개)**
> 1. `docker start blog-mysql blog-redis`
> 2. backend: `apps/blog-app/backend`에서 `./gradlew bootRun` (8080)
> 3. frontend: `apps/blog-app/frontend`에서 `npm run dev` (5173) → http://localhost:5173
> 테스트 계정: test@blog.com / password123
> helm 릴리스(blog)는 k8s에 떠있음(구 이미지). 오늘 기능 반영하려면 이미지 재빌드+helm upgrade.

> **k8s 실행법**: `kubectl apply -f manifests/07-blog-app/` → http://localhost (Ingress)
> 이미지 태그: blog-backend:1.0 / blog-frontend:1.0 (compose 이미지 재태깅, Docker Desktop k8s 공유)
> 삭제: `kubectl delete namespace blog`  /  k8s 테스트계정: k8s@blog.com / password123
> 사전설치: ingress-nginx(설치됨), metrics-server(설치+--kubelet-insecure-tls 패치)

> **실행법 (가장 간단 — 권장)**
> `apps/blog-app` 에서 `docker compose up --build -d` → 브라우저 http://localhost:5173
> 종료: `docker compose down` (데이터 유지) / `docker compose down -v` (DB까지 초기화)
> ※ compose는 자체 볼륨(mysql-data) 사용 → 기존 blog-mysql과 별개. compose 쓸 땐 `docker stop blog-mysql`로 3307 충돌 방지.
>
> **개발 모드 (코드 고치며 작업할 때)**: 백엔드 `./gradlew bootRun` + 프론트 `npm run dev` + `docker start blog-mysql`

---

## Phase 1. 백엔드 기본 CRUD

- [x] Spring Initializr로 `apps/blog-app/backend` 프로젝트 생성
  - 의존성: Spring Web, Spring Data JPA, MySQL Driver, Validation, Lombok
- [x] 로컬 MySQL 실행 + `blog` DB 생성 (Docker `blog-mysql`, 포트 3307, blog/blogpw)
- [x] `application.yml` DB 연결 설정
- [x] 엔티티: `Post`
- [x] 엔티티: `Category`
- [x] 엔티티: `Tag` (Post와 ManyToMany)
- [x] DTO: `PostCreateRequest`, `PostUpdateRequest`, `PostResponse` (record)
- [x] `PostRepository` (`JpaRepository`)
- [x] `PostService` (CRUD 비즈니스 로직)
  - 부속: `CategoryRepository`, `TagRepository` 추가, `Post`에 update/replaceTags 도메인 메서드 추가
- [x] `PostController` (`/api/posts` REST API)
- [ ] Category, Tag 동일 패턴으로 구현
- [x] 전역 예외 처리 (`@RestControllerAdvice`)
  - `NotFoundException`(404), 검증 실패(400), 기타(500), 표준 `ErrorResponse`
- [x] 검증: Post CRUD 전체 + 예외(400/404) 동작 확인 (Docker MySQL 연동, 한글 정상)
- [x] Category, Tag REST API (`/api/categories`, `/api/tags`) — 생성/조회/삭제 + 중복 409
  - 부속: `DuplicateException`(409) 추가, 각 Create/Response DTO + Service

## Phase 2.5. 기능 강화 (글 탐색·관리) ✅
- [x] 페이지네이션 (`GET /api/posts?page=&size=`, `PageResponse` DTO)
- [x] 검색 (`?q=` 제목·내용, JPQL 동적 쿼리)
- [x] 카테고리 필터 (`?categoryId=`)
- [x] 내가 쓴 글 (`GET /api/posts/mine`, 인증 필요)
- [x] 조회수 (글 상세 볼 때마다 +1, 더티 체킹)
- [x] 프론트: 검색창 + 카테고리 드롭다운 + 페이지 버튼 + "내 글" 메뉴 + 조회수 표시
- [x] 검증: 페이징/검색/필터/내글(401)/조회수 전부 확인

## Phase 2.6. 소셜·정렬 강화 ✅
- [x] 좋아요/댓글 수 **비정규화**(Post에 likeCount/commentCount 컬럼, 토글·작성/삭제 시 동기화)
- [x] 목록·상세에 ❤️좋아요 / 💬댓글 / 👁조회수 표시
- [x] 정렬 옵션: 최신순 / 조회수순 / 인기순(`?sort=latest|views|likes`)
- [x] 태그 필터 (`?tag=`, JPQL 서브쿼리) + 프론트 태그 클릭 필터(URL 쿼리)
- [x] 검증: 카운터(좋아요1/댓글2)·인기순 정렬·태그 필터 동작 확인
- 참고: 비정규화라 기존(이전에 만든) 글의 카운터는 0에서 시작 (신규 액션부터 정확)

## Phase 2.9. 새 기능 (천천히 진행 중)
- [x] **프로필 수정** — 닉네임 변경(PATCH /api/auth/me) + 비번 변경(PUT /api/auth/me/password, 현재 비번 확인)
  - User 도메인 메서드(changeNickname/changePassword), DTO 2개, AuthService/Controller, ProfilePage(/profile), 네비 링크
  - 검증: 닉네임 변경·틀린비번 401·정상 204·새비번 로그인 확인
- [x] **북마크** — 글 저장/해제 토글(`POST /api/bookmarks/{postId}`) + 상태 조회 + 내 목록(`GET /api/bookmarks`)
  - Bookmark 엔티티(user↔post unique), Service/Controller, 상세 🔖 버튼 + /bookmarks 페이지 + 네비
  - 검증: 토글 true/false·상태·목록·미인증 401
- [x] **알림** — 내 글에 댓글/좋아요 시 작성자에게 알림 생성 (본인 행동 제외)
  - Notification 엔티티(type/actor/postId/read), Service, Comment·Like 서비스에서 notify() 호출
  - API: 목록·안읽음수(`/unread-count`)·모두읽음(`POST /read`)
  - 프론트: 네비 🔔 벨(20초 폴링 뱃지) + /notifications 페이지(진입 시 읽음 처리)
  - 검증: 댓글+좋아요 알림 2개·본인행동 제외·읽음처리 0 확인

## Phase 2.8. 대댓글 + 이미지 업로드 ✅
- [x] 대댓글: Comment self참조(parent), 1단계 깊이(답글의 답글은 평탄화), 중첩 응답
  - 프론트: 댓글별 "답글" 버튼 + 들여쓰기 답글 목록 / 검증: 부모+답글2 중첩 확인
- [x] 이미지 업로드: `POST /api/uploads`(multipart, 인증) → UUID 저장 → `/uploads/**` 정적 서빙
  - Post에 `thumbnailUrl` 추가, 목록/상세 썸네일 표시, PostForm 업로드+미리보기
  - `app.upload-dir`(UPLOAD_DIR 환경변수), Vite/nginx/ingress `/uploads` 프록시
  - 검증: 업로드 200·정적서빙 200·미인증 401·비이미지 400
  - [x] compose: 업로드 named volume + UPLOAD_DIR + nginx /uploads 프록시(+5MB)
  - [x] k8s(helm+raw): uploads PVC(RWO) + 백엔드 마운트 + Ingress /uploads → backend
  - [x] 검증: helm lint/template(PVC·마운트·ingress 렌더) + compose config 유효
  - 주의: RWO PVC라 백엔드 multi-replica 시 공유 불가 → 그땐 RWM/오브젝트스토리지 필요
  - 배포 반영: k8s/compose에 오늘 기능 올리려면 이미지 재빌드(blog-backend:1.0/blog-frontend:1.0) 후 helm upgrade / compose up --build

## Phase 2.7. 디자인 개편 ✅ (모던 SaaS + 다크모드)
- [x] 테마 시스템: CSS 변수 + `data-theme` + localStorage (🌙/☀️ 토글, 시스템 설정 기본)
- [x] 레이아웃: 상단 네비 + 왼쪽 카테고리 사이드바(카드형, sticky) + 메인
- [x] 사이드바: 카테고리별 글 개수(`CategoryResponse.postCount`) + 태그 위젯(상위 8개)
- [x] 인디고 포인트색, 둥근 카드, 그림자, 전 페이지 토큰화
- [x] 페이지네이션 양끝 정렬, 반응형(모바일 사이드바 스택)
- [x] 검증: 라이트/다크 토글·사이드바 필터·회귀 확인 / 스펙: docs/superpowers/specs/2026-06-11-...

## Phase 2. 인증 + 풍부한 기능

- [x] 엔티티: `User` (+ `Role` enum, `UserRepository`)
- [x] Spring Security 의존성 추가
- [x] JWT 라이브러리 추가 (`jjwt` 0.12.6)
- [x] `JwtTokenProvider` (발급/검증, application.yml jwt 설정)
- [x] `JwtAuthenticationFilter`
- [x] `SecurityConfig` (필터 체인, 공개/보호 경로, BCrypt)
- [x] 회원가입 API (`POST /api/auth/signup`) — BCrypt 암호화, 중복 409
- [x] 로그인 API (`POST /api/auth/login`) — JWT 발급, 불일치 401
  - 검증 완료: 가입→로그인→토큰→보호 API 통과 확인 (토큰 없으면 차단)
  - [x] `JwtAuthenticationEntryPoint` 추가 → 인증 없는 요청 401 + JSON 응답 (검증 완료)
- [x] `Post` 엔티티에 작성자(`User`) 연관관계 + authorNickname 응답
- [x] 엔티티: `Comment` (Post와 N:1, User와 N:1)
- [x] Comment CRUD API (`/api/posts/{id}/comments`, `/api/comments/{id}`)
- [x] 엔티티: `PostLike` (post_id+user_id unique)
- [x] 좋아요 토글 API (`POST /api/posts/{id}/like`)
- [x] 본인 글/댓글만 수정/삭제 권한 체크 (`ForbiddenException` 403)
- [x] 검증: 2계정으로 작성자/권한/댓글/좋아요 전체 시나리오 통과

## Phase 3. Redis 캐시 + 검색 ✅
- [x] 로컬 Redis 실행 (dev: `blog-redis` 컨테이너 6379)
- [x] `spring-boot-starter-data-redis` + `-cache` 추가
- [x] `application.yml` Redis 연결 (`REDIS_HOST` 환경변수)
- [x] 캐싱 대상: **카테고리 목록**(@Cacheable, 사이드바용) — TTL 10분
  - 좋아요 카운트는 Phase 2.6 비정규화로 이미 해결 → Redis는 읽기캐시 예제로 카테고리 선택
- [x] 캐시 무효화: 글/카테고리 생성·삭제 시 @CacheEvict (개수 변동 반영)
- [x] record 캐싱 직렬화 이슈 해결 (EVERYTHING 타이핑으로 @class 포함)
- [x] 검색 API (`GET /api/posts/search?q=`) — 별도 엔드포인트, 관련도순
- [x] MySQL Full-Text Index 추가 (ngram 파서 — 한글 검색 / 앱 시작 시 자동 생성)
- [x] 검색 쿼리 (`MATCH...AGAINST IN NATURAL LANGUAGE MODE`, 네이티브 + 페이징)
- [x] 검증: 캐시 적중/무효화 + 검색(q=기능→7개) 정상
- compose/k8s에도 redis 추가 (6-5 완료, 프론트 검색은 q 있으면 /search 호출)

## Phase 4. React 프론트엔드

- [x] `apps/blog-app/frontend` Vite + React 프로젝트 생성
- [x] React Router 설정
- [x] API 클라이언트 (axios) + 인터셉터로 JWT 자동 첨부
- [x] 로그인/회원가입 페이지
- [x] 글 목록 페이지 (페이지네이션은 추후)
- [x] 글 상세 페이지 (댓글, 좋아요 포함)
- [x] 글 작성/수정 페이지
- [ ] 검색 결과 페이지 (Phase 3 검색 API 후)
- [x] 공통 레이아웃 (헤더 네비)
- [x] CORS 설정 (백엔드 SecurityConfig)
- [x] 검증: 브라우저에서 전체 흐름 직접 테스트 완료
- [x] 권한 UI: 본인 글/댓글만 수정·삭제 버튼 노출 (authorId 비교, `/api/auth/me`)
- [x] 글 목록 최신순 정렬 (createdAt DESC)
- [x] 스타일 개선 (GitHub 다크풍, 카드/배지/폼)
- [ ] (남음) 페이지네이션, 검색 페이지, 더 세밀한 스타일

## Phase 5. Docker화

- [x] `backend/Dockerfile` (멀티스테이지: JDK 빌드 → JRE 실행)
- [x] `frontend/Dockerfile` (npm build → nginx 정적 서빙 + SPA 라우팅)
- [x] `apps/blog-app/docker-compose.yml` (backend + frontend + mysql)
- [x] 환경변수로 DB 주소/비번/JWT 시크릿 주입 (Spring relaxed binding)
- [x] 검증: `docker compose up` 한 번에 전체 동작 (회원가입~글작성 확인)
- [ ] (선택) redis 컨테이너 추가는 Phase 3 때

## Phase 6. 쿠버네티스 배포 ★

폴더: `manifests/07-blog-app/`

- [x] 6-1. Namespace `blog` 생성 (00-namespace.yaml)
- [x] 6-2. MySQL Secret (root/user 비번) (01-mysql-secret.yaml)
- [~] 6-3. MySQL ConfigMap — utf8mb4는 StatefulSet args로 처리(별도 불필요)
- [x] 6-4. MySQL StatefulSet + PVC(volumeClaimTemplates 2Gi) + Headless Service (02-mysql.yaml)
- [x] 6-5. Redis Deployment + Service (03b-redis.yaml) + backend에 REDIS_HOST 주입
- [x] 6-6. Backend ConfigMap (DB 주소) (03-backend-config.yaml)
- [x] 6-7. Backend Secret (JWT) + DB계정은 mysql-secret 참조 (03/04)
- [x] 6-8. Backend Deployment + Service (probe·리소스제한) (04-backend.yaml)
- [x] 6-9. Frontend Deployment + Service (05-frontend.yaml)
- [x] 6-10. NGINX Ingress Controller (기설치 확인) + metrics-server 설치
- [x] 6-11. Ingress 리소스 (`/api`→backend, `/`→frontend) (06-ingress.yaml)
- [x] 6-12. Backend HPA (CPU 50% 기준, 1~5 replicas) (07-backend-hpa.yaml)
- [x] 6-13. 부하 테스트 (클러스터 내 busybox 8병렬) → CPU 192% → 1→5 스케일업 확인
- [x] 검증: 전 Pod Running + Ingress 접속 + 회원가입~글작성 + HPA 스케일업 성공
- 부록: 프론트를 상대경로 `/api`로 전환 (Vite proxy / nginx proxy / Ingress가 각각 라우팅 → CORS 불필요)

## Phase 7. Helm 차트화 ✅

- [x] `charts/blog-app/` 차트 초기화 (Chart.yaml v0.1.0)
- [x] templates 작성 (secret/configmap/mysql/redis/backend/frontend/ingress/hpa)
- [x] `values.yaml` 변수화 (이미지·replicas·리소스·시크릿·redis/ingress/hpa 토글)
- [x] `values-dev.yaml`(HPA off), `values-prod.yaml`(replicas 2, HPA 2~10)
- [x] `helm lint` 통과 + `helm template`로 dev/prod 오버라이드 검증
- [x] `helm install blog charts/blog-app -n blog --create-namespace -f values-dev.yaml` 배포 성공
- [x] 검증: 4 Pod Running + Ingress e2e(회원가입~카테고리 생성) 통과
- helm CLI 설치: `winget install Helm.Helm` (v4.2.0)
- 삭제: `helm uninstall blog -n blog`

---

## 메모

진행 중 막힌 점이나 결정 사항은 여기 짧게 추가.
