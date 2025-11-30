# 🚀 Spring Boot 4.0 + OpenTelemetry 마이그레이션 가이드

## 📋 개요

이 문서는 Spring Boot 3.x의 수동 OpenTelemetry 설정에서 **Spring Boot 4.0의 공식 OpenTelemetry 통합**으로 마이그레이션한 내용을 설명합니다.

## 🎯 주요 변경 사항

### 1. **공식 `spring-boot-starter-opentelemetry` 사용**

Spring Boot 4.0에서는 OpenTelemetry를 **First-class Citizen**으로 지원합니다.

**변경 전 (Spring Boot 3.x):**
```groovy
// 여러 개의 OpenTelemetry 의존성 수동 추가
implementation platform('io.opentelemetry:opentelemetry-bom:1.32.0')
implementation 'io.opentelemetry:opentelemetry-api'
implementation 'io.opentelemetry:opentelemetry-sdk'
implementation 'io.opentelemetry:opentelemetry-exporter-otlp'
implementation 'io.micrometer:micrometer-tracing-bridge-otel'
```

**변경 후 (Spring Boot 4.0):**
```groovy
// 단일 스타터로 모든 것 해결
implementation 'org.springframework.boot:spring-boot-starter-opentelemetry'
```

### 2. **자동 구성 (Auto-Configuration)**

**변경 전:** 수동으로 `@Configuration` 클래스 작성
```java
@Configuration
public class OtelConfig {
    @Bean
    public OpenTelemetry openTelemetry(...) {
        // 수동으로 SDK 설정
    }
}
```

**변경 후:** 설정 파일 삭제! Spring Boot가 자동으로 구성
```
✅ OtelConfig.java 삭제
✅ 모든 Bean 정의 불필요
✅ 자동 계측(Auto-instrumentation)
```

### 3. **표준 환경변수 사용**

Spring Boot 4.0은 **OpenTelemetry SDK 표준 환경변수**를 자동으로 인식합니다.

```yaml
# application.yml - 최소 설정만 필요
spring:
  application:
    name: api-server

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

```yaml
# docker-compose.yml - 표준 OTEL 환경변수
environment:
  OTEL_SERVICE_NAME: api-server
  OTEL_EXPORTER_OTLP_ENDPOINT: http://otel-collector:4317
  OTEL_EXPORTER_OTLP_PROTOCOL: grpc
  OTEL_TRACES_EXPORTER: otlp
  OTEL_METRICS_EXPORTER: otlp
  OTEL_LOGS_EXPORTER: otlp
  OTEL_RESOURCE_ATTRIBUTES: service.namespace=observability-demo,service.version=1.0.0
```

### 4. **Micrometer 2.0 통합**

Spring Boot 4.0은 Micrometer 2.0을 사용하며, OpenTelemetry와의 통합이 더욱 강화되었습니다.

```groovy
// Prometheus 메트릭 지원
implementation 'io.micrometer:micrometer-registry-prometheus'
```

## 📦 마이그레이션 단계

### Step 1: build.gradle 업데이트

```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '4.0.0'
    id 'io.spring.dependency-management' version '1.1.7'
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    // Spring Boot 스타터
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    
    // ✨ 새로운 공식 OpenTelemetry 스타터
    implementation 'org.springframework.boot:spring-boot-starter-opentelemetry'

    // Micrometer 2.0 (Prometheus 메트릭)
    implementation 'io.micrometer:micrometer-registry-prometheus'

    // 구조화된 로깅
    implementation 'net.logstash.logback:logstash-logback-encoder:8.0'

    // 테스트
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

### Step 2: OtelConfig.java 삭제

```bash
rm src/main/java/com/donguri/apiserver/config/OtelConfig.java
```

**이유:**
- Spring Boot 4.0이 자동으로 OpenTelemetry를 구성합니다
- `OpenTelemetry`, `Tracer`, `Meter` 등의 Bean이 자동 생성됩니다
- 수동 설정이 불필요합니다

### Step 3: application.yml 간소화

```yaml
spring:
  application:
    name: api-server

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
  metrics:
    distribution:
      percentiles-histogram:
        http.server.requests: true

logging:
  level:
    root: INFO
    com.donguri.apiserver: DEBUG
    io.opentelemetry: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
    level: "%5p [${spring.application.name:},%X{trace_id},%X{span_id}]"
```

**핵심:** OpenTelemetry 설정은 **환경변수**로 제어합니다!

### Step 4: docker-compose.yml 환경변수 설정

```yaml
api-server:
  build:
    context: ./api-server
    dockerfile: Dockerfile
  container_name: api-server
  ports:
    - "8080:8080"
  environment:
    # OpenTelemetry SDK 표준 환경변수
    OTEL_SERVICE_NAME: api-server
    OTEL_EXPORTER_OTLP_ENDPOINT: http://otel-collector:4317
    OTEL_EXPORTER_OTLP_PROTOCOL: grpc
    OTEL_TRACES_EXPORTER: otlp
    OTEL_METRICS_EXPORTER: otlp
    OTEL_LOGS_EXPORTER: otlp
    OTEL_RESOURCE_ATTRIBUTES: service.namespace=observability-demo,service.version=1.0.0,deployment.environment=production
    JAVA_OPTS: "-Xms256m -Xmx512m"
```

### Step 5: Dockerfile 업데이트

```dockerfile
# Build 단계
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

COPY gradlew .
COPY gradle ./gradle
COPY build.gradle .
COPY settings.gradle .
COPY src ./src

RUN ./gradlew clean bootJar -x test

# Run 단계
FROM eclipse-temurin:25-jdk
WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

## 🎓 주요 개념

### 1. **자동 계측 (Auto-Instrumentation)**

Spring Boot 4.0 + `spring-boot-starter-opentelemetry`는 다음을 자동으로 계측합니다:

- ✅ **HTTP 요청/응답** (Spring MVC, WebFlux)
- ✅ **데이터베이스 쿼리** (JDBC, R2DBC)
- ✅ **메시징** (Kafka, RabbitMQ)
- ✅ **HTTP 클라이언트** (RestTemplate, WebClient)
- ✅ **Redis, MongoDB** 등 외부 서비스 호출

### 2. **표준 환경변수**

| 환경변수 | 설명 | 예시 |
|---------|------|------|
| `OTEL_SERVICE_NAME` | 서비스 이름 | `api-server` |
| `OTEL_EXPORTER_OTLP_ENDPOINT` | Collector 엔드포인트 | `http://otel-collector:4317` |
| `OTEL_EXPORTER_OTLP_PROTOCOL` | 프로토콜 | `grpc` 또는 `http/protobuf` |
| `OTEL_TRACES_EXPORTER` | Trace exporter | `otlp`, `zipkin`, `none` |
| `OTEL_METRICS_EXPORTER` | Metric exporter | `otlp`, `prometheus`, `none` |
| `OTEL_LOGS_EXPORTER` | Log exporter | `otlp`, `none` |
| `OTEL_RESOURCE_ATTRIBUTES` | 리소스 속성 | `key1=value1,key2=value2` |

### 3. **Micrometer Tracing 통합**

```java
@RestController
public class HelloController {
    private final Counter helloCounter;

    public HelloController(MeterRegistry meterRegistry) {
        // Micrometer 메트릭 - 자동으로 OpenTelemetry로 전송됨
        this.helloCounter = Counter.builder("api.hello.requests")
            .description("Total number of hello requests")
            .tag("endpoint", "/api/hello")
            .register(meterRegistry);
    }

    @GetMapping("/hello")
    public String hello(@RequestParam String name) {
        // 자동으로 Trace Span 생성됨!
        helloCounter.increment();
        return "Hello, " + name + "!";
    }
}
```

**자동 생성되는 것들:**
- ✅ HTTP Span (메서드, URL, 상태 코드)
- ✅ Trace ID, Span ID (로그에 자동 삽입)
- ✅ 메트릭 → Trace 연결 (Exemplars)

## 🚀 실행 방법

### 1. 빌드 및 실행

```bash
# 프로젝트 루트에서
docker compose up -d --build

# 로그 확인
docker compose logs -f api-server
```

### 2. 검증

```bash
# 헬스체크
curl http://localhost:8080/actuator/health

# API 호출 (Trace 생성)
curl http://localhost:8080/api/hello?name=SpringBoot4.0

# Prometheus 메트릭
curl http://localhost:8080/actuator/prometheus
```

### 3. Grafana에서 확인

1. **http://localhost:3000** 접속
2. **Explore** > **Tempo** 선택
3. TraceQL 쿼리:
   ```traceql
   {service.name="api-server"}
   ```
4. Trace를 클릭하면 **로그와 메트릭이 자동으로 연결**됩니다!

## 📊 마이그레이션 전후 비교

| 항목 | Spring Boot 3.x (수동) | Spring Boot 4.0 (자동) |
|------|------------------------|------------------------|
| **의존성 개수** | 7개 이상 | 1개 (`spring-boot-starter-opentelemetry`) |
| **설정 클래스** | OtelConfig.java (100+ 줄) | ❌ 불필요 |
| **Bean 정의** | 수동 정의 필요 | ✅ 자동 생성 |
| **환경변수 관리** | Custom 속성 | ✅ OTEL 표준 |
| **계측 범위** | 수동 추가 | ✅ 자동 계측 |
| **Exemplars** | 수동 설정 | ✅ 자동 지원 |
| **유지보수성** | 낮음 | ✅ 높음 |

## ✅ 장점

### 1. **간소화된 설정**
- 100줄 이상의 설정 코드 → **0줄**
- 복잡한 Bean 의존성 관리 → **자동화**

### 2. **표준 준수**
- OpenTelemetry SDK 표준 환경변수 사용
- 다른 OTel 도구와 호환성 향상

### 3. **자동 계측**
- HTTP, DB, 메시징 등 자동 계측
- 수동 Span 생성 불필요

### 4. **Micrometer 2.0 통합**
- 메트릭 ↔ Trace 자동 연결 (Exemplars)
- 더 나은 관측성

### 5. **유지보수성 향상**
- Spring Boot 업그레이드 시 자동으로 최신 OTel 버전 적용
- 설정 변경 최소화

## ⚠️ 주의사항

### 1. **Java 버전**
- Spring Boot 4.0은 **Java 21 이상** 필요
- Java 25 권장 (최신 기능 지원)

### 2. **환경변수 우선순위**
```
환경변수 (OTEL_*) > application.yml > 기본값
```

### 3. **샘플링 레이트**
```bash
# 100% 샘플링 (개발/테스트)
OTEL_TRACES_SAMPLER: always_on

# 10% 샘플링 (프로덕션)
OTEL_TRACES_SAMPLER: traceidratio
OTEL_TRACES_SAMPLER_ARG: 0.1
```

### 4. **로그 통합**
Logback 설정에서 MDC를 통해 Trace ID가 자동으로 삽입됩니다:
```yaml
logging:
  pattern:
    level: "%5p [${spring.application.name:},%X{trace_id},%X{span_id}]"
```

## 🔧 트러블슈팅

### 문제 1: Trace가 수집되지 않음

**확인 사항:**
```bash
# Collector 연결 확인
docker compose logs api-server | grep -i "otlp"

# 환경변수 확인
docker compose exec api-server env | grep OTEL
```

**해결:**
```yaml
# OTEL_EXPORTER_OTLP_ENDPOINT 확인
environment:
  OTEL_EXPORTER_OTLP_ENDPOINT: http://otel-collector:4317  # gRPC
  # 또는
  OTEL_EXPORTER_OTLP_ENDPOINT: http://otel-collector:4318  # HTTP
```

### 문제 2: 메트릭이 보이지 않음

**확인:**
```bash
curl http://localhost:8080/actuator/prometheus
```

**해결:**
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

### 문제 3: 로그에 Trace ID가 없음

**확인:**
```yaml
logging:
  pattern:
    level: "%5p [${spring.application.name:},%X{trace_id},%X{span_id}]"
```

## 📚 참고 자료

- [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)
- [OpenTelemetry Java SDK](https://opentelemetry.io/docs/languages/java/)
- [Spring Boot OpenTelemetry](https://docs.spring.io/spring-boot/docs/4.0.x/reference/html/actuator.html#actuator.observability)
- [Micrometer 2.0 Documentation](https://micrometer.io/docs)

## 🎉 결론

Spring Boot 4.0의 공식 OpenTelemetry 통합은:

- ✅ **설정을 극도로 단순화**
- ✅ **표준 준수로 이식성 향상**
- ✅ **자동 계측으로 생산성 향상**
- ✅ **유지보수 부담 대폭 감소**

**권장사항:** 기존 Spring Boot 3.x + 수동 OTel 설정을 사용 중이라면, Spring Boot 4.0으로 마이그레이션하여 공식 스타터를 활용하세요!

---

**작성일:** 2025-11-29  
**Spring Boot 버전:** 4.0.0  
**OpenTelemetry:** 자동 구성 (spring-boot-starter-opentelemetry)  
**상태:** ✅ 마이그레이션 완료

