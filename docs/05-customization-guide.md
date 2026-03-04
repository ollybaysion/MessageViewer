# Customization Guide

이 문서는 MessageViewer를 사내 환경에 맞춰 수정할 때 참고하는 가이드입니다.

## 1. 사내 메시지 클래스 등록

### Step 1: viewer-common에 메시지 클래스 추가

`BaseMessage`를 상속하여 사내 메시지 클래스를 정의합니다.

```java
package com.messageviewer.common.message;

import com.messageviewer.common.command.CommandType;

public class InternalOrderMessage extends BaseMessage {
    private long orderId;
    private String customerCode;
    private double totalAmount;
    // ... 사내 필드

    public InternalOrderMessage() {} // Kryo requires no-arg constructor

    public InternalOrderMessage(CommandType cmd, String source, String target, ...) {
        super(cmd, source, target);
        // ...
    }
}
```

### Step 2: KryoCodec에 클래스 등록

`KryoCodec.java`의 `createKryo()` 메서드에 클래스를 등록합니다.

```java
private Kryo createKryo() {
    Kryo kryo = new Kryo();
    kryo.register(BaseMessage.class, 10);
    kryo.register(InternalOrderMessage.class, 20);  // 추가
    // ...
    return kryo;
}
```

### Step 3: CommandType 확장

사내 커맨드 타입을 enum에 추가합니다.

```java
public enum CommandType {
    // 기존
    ORDER_CREATE, ORDER_UPDATE,
    // 사내 추가
    TRADE_EXECUTE, SETTLEMENT_PROCESS, RISK_CHECK
}
```

## 2. Agent/Service 구조 변경

### 서비스 이름 변경

모든 `sourceService`/`targetService`는 `{agent}:{service}` 형식을 따릅니다.
사내 환경에 맞게 agent와 service 이름을 변경하세요.

```
예시:
  trading-agent:order-gateway
  trading-agent:risk-engine
  settlement-agent:clearing-service
  settlement-agent:netting-service
```

### Service Graph 자동 반영

서비스 이름만 올바르게 지정하면 Service Graph가 자동으로:
- 콜론(`:`) 앞부분으로 agent 그룹 생성
- 같은 agent 내 통신은 Heap(파란 실선)
- 다른 agent 간 통신은 Kafka(주황 점선)

## 3. 메시지 소스 교체

### Kafka 소스 활성화

`application.yml`에서 Kafka 소스를 활성화하고 데모 소스를 비활성화:

```yaml
messageviewer:
  source:
    demo:
      enabled: false
    kafka:
      enabled: true
      topics: your-topic-name
      group-id: message-viewer-group
```

### 파일 소스 활성화

Kafka 파일(과거 이력)에서 메시지를 로드:

```yaml
messageviewer:
  source:
    file:
      enabled: true
      directory: /path/to/kafka-files
      pattern: "*.dat"
```

## 4. Replay 시나리오 커스터마이징

### 파일 기반 시나리오 로드

`ReplayScenarioService.init()`을 수정하여 하드코딩 대신 파일에서 로드:

```java
@PostConstruct
public void init() {
    // 시나리오 디렉토리에서 JSON 파일들을 로드
    File dir = new File("/path/to/scenarios");
    for (File f : dir.listFiles((d, n) -> n.endsWith(".json"))) {
        ReplayScenario scenario = MAPPER.readValue(f, ReplayScenario.class);
        scenarios.put(scenario.getId(), scenario);
    }
}
```

### DummyReplaySource 비활성화

실제 agent가 구동되어 처리 메시지가 실시간으로 유입되면,
`DummyReplaySource`에 `@ConditionalOnProperty`를 추가하여 비활성화:

```java
@Component
@ConditionalOnProperty(name = "messageviewer.source.dummy-replay.enabled",
                       havingValue = "true", matchIfMissing = true)
public class DummyReplaySource { ... }
```

```yaml
messageviewer:
  source:
    dummy-replay:
      enabled: false  # 실제 agent 구동 시 false
```

## 5. 프론트엔드 커스터마이징

### 뱃지 색상 추가

`index.css`에서 커맨드 타입별 뱃지 색상을 커스터마이징:

```css
.badge-trade { background: #2d1f3d; color: #a78bfa; }
.badge-settlement { background: #1f2d3d; color: #7bb8fa; }
.badge-risk { background: #3d1f1f; color: #fa7b7b; }
```

CSS 클래스 이름은 `badge-{commandType의 첫 번째 단어 소문자}`로 자동 생성됩니다.
예: `TRADE_EXECUTE` → `badge-trade`

### 개발 서버 설정

`vite.config.ts`에서 프록시 대상 변경:

```typescript
server: {
  port: 3000,
  proxy: {
    '/api': { target: 'http://your-backend:8080', changeOrigin: true },
    '/ws': { target: 'ws://your-backend:8080', ws: true, changeOrigin: true },
  },
}
```

## 6. 빌드 & 실행

```bash
# 전체 빌드
./mvnw clean install -DskipTests

# 백엔드 실행
./mvnw spring-boot:run -pl viewer-backend

# 프론트엔드 개발 서버
cd viewer-frontend && npm run dev

# 프론트엔드 프로덕션 빌드
cd viewer-frontend && npm run build
```

- 백엔드: http://localhost:8080
- 프론트엔드 개발서버: http://localhost:3000 (→ 8080 프록시)
