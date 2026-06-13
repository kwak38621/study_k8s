# blog-app — 학습용 블로그 프로젝트

study_k8s 레포에서 진행하는 **개인 학습용 블로그 웹 애플리케이션**.
Spring Boot 백엔드 + React 프론트엔드를 만들고, 최종적으로 **쿠버네티스 멀티 서비스 배포**까지 연습하는 것이 목표.

## 목적

1. **Spring Boot / JPA** 실전 연습 (DTO, Entity, Security, JWT 등)
2. **React** 프론트엔드와 REST API 연동 경험
3. **쿠버네티스 멀티 서비스 배포** 실습 (study_k8s 본래 목적)

> 진행 상황 체크리스트는 [TODO.md](TODO.md) 참조.

---

## 기술 스택

| 영역 | 스택 |
|---|---|
| 백엔드 | Spring Boot 3.x, Spring Data JPA, Spring Security, JWT |
| DB | MySQL 8.x |
| 캐시 | Redis (좋아요 카운트, 세션) |
| 검색 | MySQL Full-Text Search → 필요 시 Elasticsearch |
| 프론트엔드 | React + Vite, fetch/axios |
| 컨테이너 | Docker, docker-compose |
| 오케스트레이션 | Kubernetes (Docker Desktop k8s 또는 minikube) |

## 디렉토리 구조 (예정)

```
study_k8s/
├── apps/
│   └── blog-app/
│       ├── backend/        # Spring Boot
│       └── frontend/       # React
├── manifests/              # k8s YAML (블로그 배포용 추가)
│   └── 07-blog-app/
└── docs/blog-app/          # 본 가이드 디렉토리
    ├── README.md
    └── TODO.md
```

---

## 기능 범위

- 회원가입 / 로그인 (JWT)
- 글 CRUD (제목, 본문, 카테고리, 태그)
- 댓글 CRUD
- 좋아요 (Redis 카운트 캐싱)
- 검색 (제목/본문/태그)
- 페이지네이션, 정렬

---

## 단계별 로드맵

각 Phase는 **그 단계만으로 동작 가능한 상태**가 되도록 끊는다.

### Phase 1. 백엔드 기본 CRUD

**목표**: Spring Boot + MySQL 로컬 연동, Post CRUD API 동작

- Spring Initializr로 프로젝트 생성 (Web, JPA, MySQL Driver, Validation, Lombok)
- `application.yml` MySQL 연결
- 엔티티: `Post`, `Category`, `Tag` (ManyToMany)
- DTO: `PostCreateRequest`, `PostResponse` (record 활용)
- Repository, Service, Controller 3계층
- REST API: `GET/POST/PUT/DELETE /api/posts`, `/api/categories`, `/api/tags`
- **검증**: Postman/curl로 CRUD 동작 확인

### Phase 2. 인증 + 풍부한 기능

**목표**: 회원가입/로그인, 댓글, 좋아요까지

- 엔티티: `User`, `Comment`, `Like`
- Spring Security 설정 + JWT 발급/검증 필터
- 회원가입(`/api/auth/signup`), 로그인(`/api/auth/login`)
- Post와 User 연관관계 (작성자)
- Comment CRUD (Post와 OneToMany)
- Like 토글 API
- 권한 체크 (본인 글/댓글만 수정/삭제)
- **검증**: 인증 토큰으로 보호된 API 호출 성공

### Phase 3. Redis 캐시 + 검색

**목표**: 성능 고려한 캐싱과 검색 기능

- Redis 도입 (`spring-boot-starter-data-redis`)
- 좋아요 카운트 Redis에서 관리, 주기적으로 DB 동기화
- 검색 기능: MySQL Full-Text Search 우선 구현
- (선택) Elasticsearch 도입은 k8s 단계에서 함께 고려
- **검증**: 캐시 조회/검색 결과 정상

### Phase 4. React 프론트엔드

**목표**: 사용자가 브라우저로 블로그 사용 가능

- Vite + React 프로젝트 생성 (`apps/blog-app/frontend`)
- 라우팅 (React Router): `/`, `/posts/:id`, `/write`, `/login`, `/signup`
- API 클라이언트 (axios 또는 fetch 래퍼)
- JWT 저장 (localStorage) + 인증 헤더 자동 첨부
- 페이지 구현: 로그인, 회원가입, 글 목록, 상세, 작성/수정, 댓글, 검색
- **검증**: 회원가입 → 로그인 → 글 작성 → 댓글 → 좋아요 전체 흐름

### Phase 5. Docker화

**목표**: 각 컴포넌트를 컨테이너로 실행

- `backend/Dockerfile` (Multi-stage build, JDK → JRE)
- `frontend/Dockerfile` (build → nginx로 정적 서빙)
- `docker-compose.yml`로 backend + frontend + mysql + redis 통합 실행
- **검증**: `docker compose up` 한 번으로 전체 동작

### Phase 6. 쿠버네티스 배포 ★

**목표**: study_k8s의 본래 목적. Phase 1~6 manifest를 점진적으로 구축.

폴더: `manifests/07-blog-app/`

- **6-1**: Namespace 생성 (`blog`)
- **6-2**: MySQL — StatefulSet + PVC + Secret(비밀번호) + Headless Service
- **6-3**: Redis — Deployment + Service
- **6-4**: Backend — Deployment + Service + ConfigMap(설정) + Secret(JWT 시크릿, DB 비번)
- **6-5**: Frontend — Deployment + Service
- **6-6**: Ingress (NGINX Ingress Controller) — `/api/*` → backend, `/*` → frontend
- **6-7**: HPA — backend CPU 기반 오토스케일
- **6-8**: 부하 테스트 (k6 또는 hey)로 HPA 동작 확인
- **검증**: `kubectl get pods` 전부 Running, 브라우저로 접속 정상

### Phase 7. (선택) Helm 차트화

**목표**: 운영 편의를 위한 패키징

- `charts/blog-app/` Helm 차트 작성
- 환경별 values (`values-dev.yaml`, `values-prod.yaml`)
- `helm install blog-app ./charts/blog-app` 한 번에 배포

---

## 진행 원칙

- 한 Phase가 **동작 검증**되기 전에 다음 Phase로 넘어가지 않는다.
- 각 Phase 끝나면 [TODO.md](TODO.md)의 체크박스 업데이트.
- 배운 점/막힌 점은 `docs/blog-app/notes/`에 짧게 기록.
- 비밀값(DB 비번, JWT 시크릿)은 **절대 커밋 금지**. `.gitignore` 확인.
