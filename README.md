# Observability with OpenTelemetry + LGTM Stack

> Spring Boot API → OpenTelemetry Collector → Loki / Tempo / Mimir → Grafana

## 📋 목차

- [소개](#소개)
- [아키텍처](#아키텍처)
- [기술 스택](#기술-스택)
- [시작하기](#시작하기)
- [구성 요소](#구성-요소)
- [API 엔드포인트](#api-엔드포인트)
- [대시보드](#대시보드)
- [개선 사항](#개선-사항)

## 🎯 소개

이 프로젝트는 **OpenTelemetry**와 **LGTM Stack**(Loki, Grafana, Tempo, Mimir)을 활용한 완전한 관측성(Observability) 플랫폼입니다.

### 관측성의 3대 축

- **📊 Logs** → Grafana Loki
- **🔍 Traces** → Grafana Tempo
- **📈 Metrics** → Grafana Mimir
- **🎨 Visualization** → Grafana

## 🏗️ 아키텍처

```
┌─────────────────┐
│   API Server    │
│  (Spring Boot)  │
└────────┬────────┘
         │ OTLP (gRPC/HTTP)
         ▼
┌─────────────────┐
│ OTel Collector  │
│   (Processor)   │
└────┬───┬───┬────┘
     │   │   │
  ┌──┘   │   └──┐
  ▼      ▼      ▼
┌────┐ ┌────┐ ┌────┐
│Loki│ │Tempo│ │Mimir│
│Logs│ │Trace│ │Metric│
└─┬──┘ └─┬──┘ └─┬──┘
  │      │      │
  └──────┼──────┘
         ▼
    ┌─────────┐
    │ Grafana │
    │Dashboard│
    └─────────┘
```

## 🛠️ 기술 스택

### Application
- **Java 25** - 최신 LTS 버전
- **Spring Boot 4.0** - 웹 애플리케이션 프레임워크
- **OpenTelemetry SDK** - 계측(Instrumentation)
- **Micrometer** - 메트릭 수집

### Observability Stack
- **OpenTelemetry Collector 0.91** - 텔레메트리 데이터 수집/처리
- **Grafana Loki 2.9.3** - 로그 집계 시스템
- **Grafana Tempo 2.3.1** - 분산 추적 백엔드
- **Grafana Mimir 2.11.0** - 메트릭 저장소 (Prometheus 호환)
- **Grafana 10.2.3** - 시각화 및 대시보드

### Infrastructure
- **Docker & Docker Compose** - 컨테이너화
- **Gradle** - 빌드 도구

## 🚀 시작하기

### 전제 조건

- Docker Desktop 또는 Docker Engine (20.10+)
- Docker Compose (v2.0+)
- Java 25 (로컬 빌드 시)

### 실행 방법

1. **프로젝트 클론**
```bash
git clone <repository-url>
cd observability-with-otel-lgtm
```

2. **Docker Compose로 전체 스택 실행**
```bash
cd docker
docker-compose up -d
```

3. **서비스 확인**
```bash
docker-compose ps
```

4. **접속 URL**
- **Grafana**: http://localhost:3000
- **API Server**: http://localhost:8080
- **Loki**: http://localhost:3100
- **Tempo**: http://localhost:3200
- **Mimir**: http://localhost:8081
- **OTel Collector**: http://localhost:4317 (gRPC), http://localhost:4318 (HTTP)

### 로그 확인
```bash
# 전체 로그
docker-compose logs -f

# 특정 서비스 로그
docker-compose logs -f api-server
docker-compose logs -f otel-collector
```

### 서비스 중지
```bash
docker-compose down

# 볼륨 포함 완전 삭제
docker-compose down -v
```

## 📦 구성 요소

### 1. API Server (Spring Boot)

**위치**: `api-server/`

Spring Boot 애플리케이션으로 OpenTelemetry SDK를 통해 자동으로 계측됩니다.

**주요 기능**:
- 자동 트레이스 생성
- 커스텀 메트릭 (Micrometer)
- 구조화된 로깅
- Spring Boot Actuator 헬스체크

### 2. OpenTelemetry Collector

**위치**: `otel-collector/otel-collector-config.yaml`

**역할**:
- OTLP 프로토콜을 통해 텔레메트리 데이터 수신
- 데이터 가공 및 배치 처리
- 백엔드별 데이터 라우팅

**프로세서**:
- `memory_limiter`: 메모리 사용량 제한
- `batch`: 배치 처리로 성능 최적화
- `resource`: 리소스 속성 추가

### 3. Loki (로그)

**위치**: `docker/loki/config.yaml`

분산 로그 집계 시스템으로 레이블 기반 인덱싱을 사용합니다.

**특징**:
- 트레이스 ID로 로그-트레이스 연결
- 7일 보관 정책
- 효율적인 압축 및 저장

### 4. Tempo (트레이스)

**위치**: `docker/tempo/tempo.yaml`

분산 추적 시스템으로 높은 처리량에 최적화되어 있습니다.

**특징**:
- OTLP 네이티브 지원
- 로그 및 메트릭과 연동
- TraceQL 쿼리 언어

### 5. Mimir (메트릭)

**위치**: `docker/mimir/mimir.yaml`

Prometheus 호환 메트릭 저장소입니다.

**특징**:
- Remote Write API
- 장기 메트릭 저장
- 고가용성 및 확장성

### 6. Grafana (시각화)

**위치**: `docker/grafana/`

통합 관측성 대시보드를 제공합니다.

**기능**:
- 사전 구성된 데이터소스 (Loki, Tempo, Mimir)
- 트레이스-로그-메트릭 상호 연결
- 커스텀 대시보드
- TraceQL 및 LogQL 에디터

## 🌐 API 엔드포인트

### Health Check
```bash
GET http://localhost:8080/actuator/health
```

### Hello Endpoint
```bash
GET http://localhost:8080/api/hello?name=World
```
- 기본 응답 엔드포인트
- 메트릭 카운터 증가
- 로그 생성

### Slow Endpoint
```bash
GET http://localhost:8080/api/slow
```
- 500~1500ms 지연 시뮬레이션
- 트레이스 스팬 분석용

### Error Endpoint
```bash
GET http://localhost:8080/api/error
```
- 50% 확률로 에러 발생
- 에러 로깅 및 추적

### Metrics
```bash
GET http://localhost:8080/actuator/prometheus
```
- Prometheus 형식 메트릭

## 📊 대시보드

### 기본 대시보드 접속

1. Grafana 접속: http://localhost:3000
2. 사전 구성된 데이터소스 자동 로드
3. `API Server Observability` 대시보드 확인

### 대시보드 패널

1. **API Request Rate**: 초당 요청 수
2. **Total Requests**: 전체 요청 카운트
3. **Recent Traces**: 최근 트레이스 목록
4. **Application Logs**: 애플리케이션 로그 스트림

### 데이터 탐색

#### LogQL (Loki)
```logql
{service_name="api-server"} |= "error"
```

#### TraceQL (Tempo)
```traceql
{service.name="api-server" && duration > 500ms}
```

#### PromQL (Mimir)
```promql
rate(api_hello_requests_total[5m])
```

## ✨ 개선 사항

### 프로젝트 구조 개선

1. **OTel Collector 설정 강화**
   - ✅ Batch Processor로 성능 최적화
   - ✅ Memory Limiter로 메모리 관리
   - ✅ Resource Processor로 메타데이터 추가
   - ✅ Mimir Remote Write 지원
   - ✅ Tempo OTLP 프로토콜 사용

2. **백엔드 설정 최적화**
   - ✅ 볼륨 경로 표준화 (`/var/*`)
   - ✅ 보관 정책 설정 (7일)
   - ✅ 성능 튜닝 (ingestion rate, batch size)
   - ✅ 헬스체크 엔드포인트 설정

3. **Grafana 자동 구성**
   - ✅ 데이터소스 자동 프로비저닝
   - ✅ 트레이스-로그-메트릭 연결 설정
   - ✅ Exemplar 지원
   - ✅ 사전 구성된 대시보드

4. **API 서버 계측 강화**
   - ✅ 구조화된 로깅 (trace_id, span_id)
   - ✅ 커스텀 메트릭 (Counter)
   - ✅ Spring Boot Actuator 통합
   - ✅ 포괄적인 OpenTelemetry SDK 설정

5. **Docker Compose 개선**
   - ✅ 서비스 의존성 및 헬스체크
   - ✅ 네트워크 격리
   - ✅ 영구 볼륨 설정
   - ✅ 리소스 제한 및 재시작 정책

## 🔧 문제 해결

### 로그 확인
```bash
docker-compose logs -f [service-name]
```

### 헬스체크 확인
```bash
curl http://localhost:8080/actuator/health
curl http://localhost:3100/ready  # Loki
curl http://localhost:3200/ready  # Tempo
curl http://localhost:8081/ready  # Mimir
```

### 데이터가 보이지 않는 경우

1. API 서버에서 요청 생성
```bash
for i in {1..10}; do curl http://localhost:8080/api/hello; done
```

2. OTel Collector 로그 확인
```bash
docker-compose logs otel-collector | grep -i "error\|warn"
```

3. 데이터소스 연결 확인
   - Grafana → Configuration → Data Sources

## 📝 라이선스

MIT License

## 🤝 기여

이슈 및 풀 리퀘스트를 환영합니다!

---

**Built with ❤️ using OpenTelemetry and LGTM Stack**
