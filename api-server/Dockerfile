# 1. Build 단계
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Gradle Wrapper, build.gradle, settings.gradle 복사
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle .
COPY settings.gradle .
COPY src ./src

# Gradle 빌드
RUN ./gradlew clean bootJar -x test

# 2. Run 단계
FROM eclipse-temurin:25-jdk
WORKDIR /app

# curl 설치 (헬스체크용)
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# build 단계에서 생성된 jar 복사
COPY --from=build /app/build/libs/*.jar app.jar

# 포트 설정
EXPOSE 8080

# 환경 변수 (optional)
ENV JAVA_OPTS=""

# 실행
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
