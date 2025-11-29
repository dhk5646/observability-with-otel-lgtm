# OpenTelemetry + LGTM Stack - Quick Start Guide

## 🚀 빠른 시작

### 1단계: 서비스 시작

```bash
cd docker
docker-compose up -d
```

### 2단계: 서비스 상태 확인

```bash
docker-compose ps
```

모든 서비스가 `healthy` 상태가 될 때까지 대기 (약 1-2분)

### 3단계: 테스트 데이터 생성

```bash
# 프로젝트 루트로 이동
cd ..

# 로드 테스트 실행
./scripts/load-test.sh
```

또는 수동으로:

```bash
# 기본 요청
curl http://localhost:8080/api/hello?name=Test

# 느린 요청 (트레이스 분석용)
curl http://localhost:8080/api/slow

# 에러 발생 요청
curl http://localhost:8080/api/error
```

### 4단계: Grafana에서 확인

1. 브라우저에서 http://localhost:3000 접속
2. 왼쪽 메뉴에서 "Dashboards" 클릭
3. "API Server Observability" 대시보드 선택

## 📊 데이터 탐색

### Logs (Loki)

1. Grafana에서 "Explore" 클릭
2. 데이터소스를 "Loki" 선택
3. 쿼리 예시:
```logql
{service_name="api-server"}
{service_name="api-server"} |= "error"
{service_name="api-server"} | json | level="ERROR"
```

### Traces (Tempo)

1. Grafana에서 "Explore" 클릭
2. 데이터소스를 "Tempo" 선택
3. 쿼리 예시:
```traceql
{service.name="api-server"}
{service.name="api-server" && duration > 500ms}
{service.name="api-server" && status=error}
```

### Metrics (Mimir)

1. Grafana에서 "Explore" 클릭
2. 데이터소스를 "Mimir" 선택
3. 쿼리 예시:
```promql
# 요청 비율
rate(api_hello_requests_total[5m])

# 전체 요청 수
sum(api_hello_requests_total)

# HTTP 요청 지속 시간
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))
```

## 🔗 관측성 연결

### 로그에서 트레이스로

1. Loki에서 로그 조회
2. 로그 항목의 `trace_id` 클릭
3. 자동으로 Tempo로 이동하여 전체 트레이스 확인

### 트레이스에서 로그로

1. Tempo에서 트레이스 조회
2. 스팬 상세 정보에서 "Logs for this span" 클릭
3. 자동으로 Loki로 이동하여 관련 로그 확인

### 메트릭에서 트레이스로 (Exemplars)

1. Mimir에서 메트릭 차트 조회
2. 차트의 점(exemplar) 클릭
3. 자동으로 Tempo로 이동하여 예시 트레이스 확인

## 🛠️ 문제 해결

### 서비스가 시작되지 않는 경우

```bash
# 로그 확인
docker-compose logs [service-name]

# 예시
docker-compose logs api-server
docker-compose logs otel-collector
```

### 데이터가 보이지 않는 경우

1. API 서버 헬스 체크
```bash
curl http://localhost:8080/actuator/health
```

2. OTel Collector 상태 확인
```bash
docker-compose logs otel-collector | tail -50
```

3. 각 백엔드 헬스 체크
```bash
curl http://localhost:3100/ready  # Loki
curl http://localhost:3200/ready  # Tempo
curl http://localhost:8081/ready  # Mimir
```

### 재시작

```bash
# 서비스 재시작
docker-compose restart [service-name]

# 전체 재시작 (데이터 보존)
docker-compose down
docker-compose up -d

# 완전 초기화 (데이터 삭제)
docker-compose down -v
docker-compose up -d
```

## 📈 성능 테스트

### 부하 테스트 도구 설치 (선택사항)

```bash
# macOS
brew install hey

# 사용 예시
hey -n 1000 -c 10 http://localhost:8080/api/hello
```

### Grafana에서 모니터링

부하 테스트 실행 중 Grafana 대시보드를 열어 실시간으로:
- 요청 비율 증가
- 응답 시간 분포
- 트레이스 생성
- 로그 스트림

확인 가능

## 🎯 다음 단계

1. **커스텀 대시보드 생성**
   - Grafana에서 새 대시보드 생성
   - 패널 추가 및 쿼리 설정
   - 팀과 공유

2. **알림 설정**
   - Grafana Alert Rules 설정
   - 이메일/Slack 통합

3. **추가 계측**
   - API 서버에 커스텀 메트릭 추가
   - 비즈니스 로직 추적

4. **프로덕션 준비**
   - 보안 설정 (인증/인가)
   - 고가용성 구성
   - 백업 및 복구 전략

## 🔗 유용한 링크

- [OpenTelemetry Docs](https://opentelemetry.io/docs/)
- [Grafana Loki Docs](https://grafana.com/docs/loki/)
- [Grafana Tempo Docs](https://grafana.com/docs/tempo/)
- [Grafana Mimir Docs](https://grafana.com/docs/mimir/)
- [LogQL Syntax](https://grafana.com/docs/loki/latest/logql/)
- [TraceQL Syntax](https://grafana.com/docs/tempo/latest/traceql/)
- [PromQL Syntax](https://prometheus.io/docs/prometheus/latest/querying/basics/)

