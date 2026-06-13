# study_k8s

쿠버네티스(k8s) 학습용 레포지토리.
실습 위주로 핵심 오브젝트 → 운영/배포 → 분산/스케일링 순으로 점진적으로 확장한다.

## 디렉토리 구조

```
study_k8s/
├── manifests/      # 단계별 실습 YAML (Pod, Deployment, Service, ...)
│   ├── 01-pod/
│   ├── 02-deployment/
│   ├── 03-service/
│   ├── 04-config/        # ConfigMap, Secret
│   ├── 05-ingress/
│   └── 06-volume/        # PV, PVC, StorageClass
├── apps/           # 실습에 쓸 샘플 애플리케이션 (Dockerfile 포함)
├── scripts/        # 자주 쓰는 kubectl/helm 스크립트
└── docs/           # 학습 노트, 개념 정리
```

## 학습 로드맵

### Phase 1. 핵심 오브젝트 (manifests/01 ~ 06)
- Pod / Deployment / ReplicaSet
- Service (ClusterIP, NodePort, LoadBalancer)
- ConfigMap, Secret
- Ingress (NGINX Ingress Controller)
- Volume (PV, PVC, StorageClass)

### Phase 2. 운영 스택
- Helm 차트 작성
- CI/CD (GitHub Actions → 이미지 빌드/푸시 → 배포)
- 모니터링: Prometheus + Grafana
- 로깅: Loki 또는 ELK

### Phase 3. 실전 시나리오
- HPA(오토스케일링) + 부하 테스트
- 무중단 배포 (Rolling, Blue/Green, Canary)
- ArgoCD로 GitOps
- 장애 주입 및 복구 시나리오

## 진행 중인 프로젝트

- **blog-app**: 학습용 블로그 (Spring Boot + React + MySQL + Redis → k8s 배포)
  - 설계/가이드: [docs/blog-app/README.md](docs/blog-app/README.md)
  - **진행 상황 체크리스트: [docs/blog-app/TODO.md](docs/blog-app/TODO.md)** ← 세션 시작 시 먼저 확인

## 환경

- 로컬 클러스터: **Docker Desktop k8s** 또는 **minikube** / **kind**
- 컨테이너 런타임: Docker
- CLI: `kubectl`, `helm`

## 규칙

- 모든 YAML은 `manifests/<단계>/` 아래 두고, 파일명은 `kind-name.yaml` 형태로.
- 실습 후 배운 점은 `docs/`에 짧게 정리.
- 비공개 값(토큰/비밀번호)은 절대 커밋하지 말 것. `.gitignore`로 차단.
- 응답 및 주석은 한국어, 코드에는 짧은 한 줄 주석.
