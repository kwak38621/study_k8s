# ── 1단계: 빌드 (JDK + Gradle로 jar 생성) ──
FROM eclipse-temurin:24-jdk AS build
WORKDIR /app
# 소스 전체 복사 후 부트 jar 빌드 (테스트는 빌드 단계에서 생략)
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar -x test --no-daemon

# ── 2단계: 실행 (가벼운 JRE만) ──
FROM eclipse-temurin:24-jre
WORKDIR /app
# 빌드 단계에서 만든 실행 jar만 가져옴 (-plain.jar 제외 위해 -SNAPSHOT.jar 패턴)
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
