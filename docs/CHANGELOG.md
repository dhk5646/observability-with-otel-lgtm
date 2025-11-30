# Changelog

## [2.0.0] - 2024-11-29

### 🎉 주요 개선 사항

#### OpenTelemetry Collector
- ✅ Batch Processor 추가로 성능 최적화
- ✅ Memory Limiter로 메모리 사용량 관리
- ✅ Resource Processor로 공통 메타데이터 추가
- ✅ Mimir Remote Write 지원 추가
- ✅ Tempo OTLP 프로토콜 사용 (gRPC)
- ✅ Logs 파이프라인 추가

#### Grafana Loki
- ✅ 볼륨 경로 표준화 (`/var/loki`)
- ✅ Compactor 설정 추가
- ✅ 성능 튜닝 (ingestion rate 16MB)
- ✅ 7일 보관 정책 설정

#### Grafana Tempo
- ✅ OTLP 리시버 포트 명시적 설정
- ✅ 볼륨 경로 표준화 (`/var/tempo`)
- ✅ WAL(Write-Ahead Log) 설정
- ✅ Compaction 설정 강화
- ✅ Query timeout 설정

#### Grafana Mimir
- ✅ 볼륨 경로 표준화 (`/var/mimir`)
- ✅ TSDB 보관 기간 설정 (7일)
- ✅ Compactor 최적화
- ✅ Ruler 및 Alertmanager 설정 추가
- ✅ Results cache 설정

#### Grafana
- ✅ 데이터소스 자동 프로비저닝
- ✅ Loki-Tempo-Mimir 연동 설정
- ✅ Derived Fields로 로그→트레이스 연결
- ✅ Exemplar 지원으로 메트릭→트레이스 연결
- ✅ 사전 구성된 대시보드 추가
- ✅ TraceQL 에디터 활성화

#### API Server (Spring Boot)
- ✅ Spring Boot Actuator 추가 (헬스체크, 메트릭)
- ✅ Micrometer Prometheus 레지스트리 추가
- ✅ 구조화된 로깅 (trace_id, span_id)
- ✅ 커스텀 메트릭 구현 (Counter)
- ✅ OpenTelemetry SDK 완전 구성
  - Traces, Metrics, Logs 모두 OTLP로 전송
  - Resource Attributes 설정
  - Batch Processor 설정
- ✅ 다양한 테스트 엔드포인트 추가
  - `/api/hello` - 기본 요청
  - `/api/slow` - 지연 시뮬레이션
  - `/api/error` - 에러 발생
  - `/actuator/health` - 헬스체크
  - `/actuator/prometheus` - 메트릭 노출

#### Docker Compose
- ✅ 서비스 헬스체크 추가
- ✅ 서비스 의존성 정의 (depends_on with condition)
- ✅ 영구 볼륨 설정 (loki-data, tempo-data, mimir-data, grafana-data)
- ✅ 네트워크 격리 (observability-network)
- ✅ 환경 변수 체계화
- ✅ 재시작 정책 설정
- ✅ 리소스 제한 (JAVA_OPTS)
- ✅ 최신 이미지 버전으로 업데이트

#### 문서화
- ✅ README.md 전면 개선
  - 아키텍처 다이어그램
  - 상세한 설명
  - API 엔드포인트 문서
  - 문제 해결 가이드
- ✅ QUICKSTART.md 추가
  - 빠른 시작 가이드
  - 데이터 탐색 예시
  - LogQL, TraceQL, PromQL 쿼리 예시
- ✅ .gitignore 추가
- ✅ 로드 테스트 스크립트 추가 (`scripts/load-test.sh`)

### 🔧 버그 수정
- ✅ OTel Collector 설정 오류 수정
- ✅ Docker Compose 볼륨 마운트 경로 수정
- ✅ Java 의존성 호환성 문제 해결

### 📊 성능 개선
- ✅ 배치 처리로 네트워크 오버헤드 감소
- ✅ 메모리 제한으로 안정성 향상
- ✅ Compaction 설정으로 스토리지 최적화

### 🔗 관측성 연결
- ✅ 로그 → 트레이스 (trace_id 기반)
- ✅ 트레이스 → 로그 (시간 범위 기반)
- ✅ 메트릭 → 트레이스 (Exemplar)
- ✅ 트레이스 → 메트릭 (서비스 맵)

### 📦 새로운 파일
```
docker/grafana/provisioning/datasources/datasources.yaml
docker/grafana/provisioning/dashboards/dashboards.yaml
docker/grafana/dashboards/api-server-observability.json
scripts/load-test.sh
QUICKSTART.md
CHANGELOG.md
.gitignore
```

### 🔄 업데이트된 파일
```
otel-collector/otel-collector-config.yaml
docker/loki/config.yaml
docker/tempo/tempo.yaml
docker/mimir/mimir.yaml
docker/docker-compose.yml
api-server/build.gradle
api-server/src/main/resources/application.yml
api-server/src/main/java/com/donguri/apiserver/config/OtelConfig.java
api-server/src/main/java/com/donguri/apiserver/controller/HelloController.java
README.md
```

## [1.0.0] - Initial Release

### 초기 기능
- Spring Boot API 서버
- OpenTelemetry Collector
- Grafana Loki (로그)
- Grafana Tempo (트레이스)
- Grafana Mimir (메트릭)
- Grafana (시각화)
- Docker Compose 구성

