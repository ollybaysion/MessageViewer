# Message Provider Guide

이 문서는 실제 사내 환경에서 MessageViewer에 메시지를 제공하는 방법을 설명합니다.

## 1. Messages 탭에 메시지 제공하기

Messages 탭의 메시지들은 `CircularMessageBuffer`에 저장된 `ViewerMessage` 객체입니다.
메시지가 버퍼에 들어가면 **Service Graph**와 **Message Flow**는 자동으로 생성됩니다.

### 방법 A: MessageSource 인터페이스 구현 (권장)

`MessageSource`를 구현하면 `MessageIngestionService`가 자동으로 Kryo 역직렬화 → ViewerMessage 변환 → 버퍼 적재를 처리합니다.

```java
public interface MessageSource {
    void start(Consumer<byte[]> onMessage);  // Kryo-serialized bytes
    void stop();
    String getSourceType();
}
```

**구현 예시 (Kafka):**

```java
@Component
@ConditionalOnProperty(name = "messageviewer.source.kafka.enabled", havingValue = "true")
public class KafkaMessageSource implements MessageSource {

    private Consumer<byte[]> callback;

    @Override
    public void start(Consumer<byte[]> onMessage) {
        this.callback = onMessage;
        // Kafka consumer 초기화...
    }

    // Kafka listener에서:
    public void onKafkaMessage(byte[] kryoBytes) {
        callback.accept(kryoBytes);  // Kryo 직렬화된 바이트 전달
    }
    // ...
}
```

**처리 파이프라인:**
```
byte[] (Kryo) → KryoCodec.deserialize() → BaseMessage → JsonConverter.convert() → ViewerMessage → Buffer
```

이 경로를 사용하려면:
1. `viewer-common`에 메시지 클래스를 `BaseMessage` 상속으로 정의
2. `KryoCodec`에 해당 클래스를 등록
3. `MessageSource` 구현체를 `@Component`로 등록

### 방법 B: ViewerMessage 직접 생성하여 버퍼에 추가

Kryo 역직렬화 없이 직접 `ViewerMessage`를 만들어 버퍼에 넣을 수도 있습니다.
(DummyReplaySource가 이 방식을 사용합니다.)

```java
@Component
public class MyCustomSource {

    private final CircularMessageBuffer buffer;

    public MyCustomSource(CircularMessageBuffer buffer) {
        this.buffer = buffer;
    }

    public void addMessage(/* your data */) {
        ViewerMessage msg = new ViewerMessage(
            UUID.randomUUID().toString(),   // id: 뷰어 내부 고유 ID
            "business-msg-001",             // messageId: 같은 흐름이면 동일 값
            Instant.now(),                  // timestamp
            "ORDER_CREATE",                 // commandType
            "agent-alpha:order-service",    // sourceService (agent:service 형식 필수)
            "agent-beta:payment-service",   // targetService (agent:service 형식 필수)
            "{요약 텍스트}",                  // summary (200자 이내)
            "{전체 JSON 문자열}"              // jsonData
        );
        buffer.add(msg);
    }
}
```

### 핵심 규칙

| 규칙 | 이유 |
|------|------|
| `sourceService`/`targetService`는 `agent:service` 형식 | Service Graph가 agent 그룹을 구분 |
| 같은 비즈니스 흐름의 메시지는 동일한 `messageId` 사용 | Message Flow에서 흐름 추적 |
| `jsonData`는 유효한 JSON 문자열 | 상세 뷰에서 JSON 트리로 파싱 |
| `summary`는 200자 이내 | 목록 뷰에서 미리보기 표시 |

### 자동 생성 관계

```
Messages 탭에 메시지 추가
    │
    ├──→ Service Graph: sourceService/targetService에서 노드와 엣지 자동 계산
    │    - 같은 agent면 Heap(파란 실선), 다른 agent면 Kafka(주황 점선)
    │
    └──→ Message Flow: 동일 messageId를 가진 메시지를 시간순 정렬하여 흐름 표시
         - 별도 작업 불필요, messageId만 올바르게 설정하면 됨
```

## 2. Replay Scenarios에 메시지 제공하기

Replay 탭은 고정된 입력 메시지 세트를 보여줍니다.
실제 환경에서는 Kafka 파일 리플레이 시나리오에 해당합니다.

### ReplayScenarioService 수정

현재 `ReplayScenarioService`는 데모 데이터를 하드코딩으로 생성합니다.
실제 환경에서는 파일이나 설정으로부터 시나리오를 로드하도록 변경하세요.

```java
@Service
public class ReplayScenarioService {

    @PostConstruct
    public void init() {
        // 옵션 1: 파일에서 로드
        scenarios.put("my-scenario", loadFromFile("/path/to/scenario.json"));

        // 옵션 2: Kafka 파일(*.dat)에서 Kryo 역직렬화하여 로드
        scenarios.put("my-scenario", loadFromKafkaFile("/path/to/replay.dat"));
    }

    private ReplayScenario loadFromFile(String path) {
        // JSON 파일 파싱 → ReplayScenario 객체
        // inputMessages는 ViewerMessage 리스트
    }
}
```

### Replay 시나리오 JSON 구조

시나리오를 JSON 파일로 관리하는 경우:

```json
{
  "id": "scenario-order-flow",
  "name": "Order Processing Flow",
  "description": "주문 처리 시나리오: 120건의 Kafka 입력 메시지",
  "inputMessages": [
    {
      "id": "uuid-1",
      "messageId": "ord-0001",
      "timestamp": "2026-03-04T15:00:00Z",
      "commandType": "ORDER_CREATE",
      "sourceService": "agent-alpha:order-service",
      "targetService": "agent-beta:payment-service",
      "summary": "{ \"orderId\": 10001, ... }",
      "jsonData": "{ \"orderId\": 10001, \"customerName\": \"Alice\", \"amount\": 999.99 }"
    }
  ]
}
```

### 핵심 규칙

| 규칙 | 이유 |
|------|------|
| 각 메시지는 완전한 `ViewerMessage` 형식 | 클릭 시 상세 JSON 트리 표시 |
| 100건 이상 권장 | 실제 디버깅 시나리오 규모 반영 |
| `messageId`는 시나리오 내에서 고유하게 유지 | Message Flow에서 각 메시지를 개별 추적 |
| `sourceService`/`targetService`는 `agent:service` 형식 | Kafka/Heap 뱃지 표시에 필요 |

## 3. DummyReplaySource (시뮬레이션)

`DummyReplaySource`는 Replay 시나리오의 입력 메시지를 받아서 시뮬레이션된 처리 메시지를 생성합니다.

**동작 방식:**
1. 시작 시 모든 Replay 시나리오의 `inputMessages`를 버퍼에 추가
2. 각 입력 메시지의 target service가 속한 agent 내에서 1~2개의 intra-agent(heap) 처리 메시지를 생성
3. 생성된 메시지는 원본과 같은 `messageId`를 가짐 → Message Flow에서 전체 흐름 확인 가능

**실제 환경 적용 시:**
- 실제 agent가 구동되면 DummyReplaySource 대신 실제 처리된 메시지가 `MessageSource`를 통해 유입
- DummyReplaySource는 `@ConditionalOnProperty`로 제어하여 개발 모드에서만 활성화 가능
