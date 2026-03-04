# Data Model

## ViewerMessage (핵심 메시지 모델)

모든 탭(Messages, Service Graph, Message Flow, Replay)에서 사용되는 통합 메시지 모델입니다.

### Java (Backend)

```java
public class ViewerMessage {
    String id;              // 뷰어 내부 고유 ID (UUID)
    String messageId;       // 비즈니스 메시지 ID (flow 추적용, 동일 흐름의 메시지들이 같은 값)
    Instant timestamp;      // 메시지 발생 시간
    String commandType;     // 커맨드 타입 (예: ORDER_CREATE, PAYMENT_PROCESS)
    String sourceService;   // 발신 서비스 (예: "agent-alpha:order-service")
    String targetService;   // 수신 서비스 (예: "agent-beta:payment-service")
    String summary;         // JSON 데이터 요약 (200자 제한)
    String jsonData;        // 메시지 전체 JSON 데이터
}
```

### TypeScript (Frontend)

```typescript
interface ViewerMessage {
  id: string;
  messageId: string | null;
  timestamp: string;          // ISO 8601 format
  commandType: string;
  sourceService: string;
  targetService: string | null;
  summary: string;
  jsonData: string;           // JSON string, 클릭 시 파싱하여 트리 뷰로 표시
}
```

### 필드 상세

| Field | 용도 | 예시 |
|-------|------|------|
| `id` | 뷰어 내부 식별자. 메시지 상세 조회에 사용 | `"a1b2c3d4-..."` |
| `messageId` | 동일 비즈니스 흐름의 메시지를 묶는 ID. Message Flow에서 사용 | `"ord-0001"` |
| `timestamp` | 메시지 발생 시각 | `"2026-03-04T15:30:45Z"` |
| `commandType` | 메시지 유형. 필터링에 사용 | `"ORDER_CREATE"` |
| `sourceService` | `{agent}:{service}` 형식. Service Graph 노드/엣지에 사용 | `"agent-alpha:order-service"` |
| `targetService` | `{agent}:{service}` 형식 | `"agent-beta:payment-service"` |
| `summary` | jsonData의 앞 200자 요약. 목록에서 미리보기용 | `"{ \"orderId\": 10001, ..."` |
| `jsonData` | 메시지 전문 JSON. 상세 뷰에서 전체 표시 | 전체 JSON 문자열 |

## ReplayScenario

```java
public class ReplayScenario {
    String id;                          // 시나리오 고유 ID
    String name;                        // 시나리오 이름
    String description;                 // 시나리오 설명
    List<ViewerMessage> inputMessages;  // 고정 입력 메시지 목록
}
```

## Service Name Format

서비스 이름은 반드시 `{agent-name}:{service-name}` 형식을 따라야 합니다.

```
agent-alpha:order-service
         ^           ^
     agent name   service name
```

이 형식이 중요한 이유:
- **Service Graph**: 콜론(`:`)으로 split하여 agent 그룹을 판별
- **Kafka/Heap 판별**: source와 target의 agent가 다르면 Kafka, 같으면 Heap
- **시각화**: Agent 별 그룹 박스 내에 service 노드를 배치

## CommandType

`viewer-common`의 `CommandType` enum에 정의됩니다. 실제 환경에서는 사내 커맨드 타입으로 교체하세요.

```java
public enum CommandType {
    ORDER_CREATE,
    ORDER_UPDATE,
    ORDER_CANCEL,
    PAYMENT_PROCESS,
    INVENTORY_SYNC,
    USER_REGISTER,
    USER_UPDATE,
    NOTIFICATION_SEND
}
```

이 값이 `ViewerMessage.commandType` 필드에 문자열로 저장되며, 프론트엔드의 필터링과 뱃지 색상에 사용됩니다.
