# ── 1단계: 빌드 (Node로 정적 파일 생성) ──
FROM node:18-alpine AS build
WORKDIR /app
# 의존성 먼저 설치 (캐시 효율: package.json 안 바뀌면 npm install 재사용)
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

# ── 2단계: nginx로 정적 파일 서빙 ──
FROM nginx:alpine
# 빌드 결과(dist)를 nginx 웹루트로 복사
COPY --from=build /app/dist /usr/share/nginx/html
# SPA 라우팅용 nginx 설정 교체
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
