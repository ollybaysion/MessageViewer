# API Reference

## REST Endpoints

### Messages (`/api/messages`)

#### GET `/api/messages`
페이징된 메시지 목록 조회.

| Param | Type | Default | Description |
|-------|------|---------|-------------|
| page | int | 0 | 페이지 번호 (0-based) |
| size | int | 50 | 페이지 크기 |
| commandType | string | - | 커맨드 타입 필터 (선택) |
| keyword | string | - | 키워드 검색 (선택, summary/jsonData에서 검색) |
| order | string | DESC | 정렬 순서 (ASC/DESC, timestamp 기준) |

**Response:**
```json
{
  "content": [ViewerMessage],
  "page": 0,
  "size": 50,
  "totalElements": 907,
  "totalPages": 19
}
```

#### GET `/api/messages/{id}`
뷰어 내부 ID로 메시지 상세 조회.

#### GET `/api/messages/command-types`
버퍼 내 존재하는 커맨드 타입 목록 반환.

**Response:** `["ORDER_CREATE", "PAYMENT_PROCESS", ...]`

#### GET `/api/messages/stats`
버퍼 통계 반환.

**Response:**
```json
{
  "totalCount": 907,
  "oldestTimestamp": "2026-03-04T15:30:45Z",
  "newestTimestamp": "2026-03-04T16:01:44Z",
  "messagesPerSecond": 64.8
}
```

#### GET `/api/messages/service-graph`
Service Graph 데이터 반환. 버퍼 내 메시지에서 자동 계산.

**Response:**
```json
{
  "nodes": [{ "id": "agent-alpha:order-service", "messageCount": 150 }],
  "edges": [{ "source": "agent-alpha:order-service", "target": "agent-beta:payment-service", "count": 40, "topCommandType": "ORDER_CREATE" }]
}
```

#### GET `/api/messages/message-ids?limit=200`
버퍼 내 고유 messageId 목록.

#### GET `/api/messages/flow/{messageId}`
특정 messageId의 메시지 흐름 (timestamp 순 정렬).

**Response:**
```json
{
  "messageId": "ord-0001",
  "steps": [ViewerMessage, ViewerMessage, ...]
}
```

### Replay (`/api/replay`)

#### GET `/api/replay/scenarios`
모든 리플레이 시나리오 목록 (inputMessages 포함).

**Response:**
```json
[
  {
    "id": "scenario-order-flow",
    "name": "Order Processing Flow",
    "description": "120 order messages...",
    "inputMessages": [ViewerMessage, ...]
  }
]
```

#### GET `/api/replay/scenarios/{id}`
특정 시나리오 상세 조회.

#### GET `/api/replay/message-ids`
모든 시나리오에 걸친 고유 messageId 목록 반환.

**Response:** `["ord-0001", "ord-0002", ..., "chain-0150"]`

## WebSocket (STOMP over SockJS)

**Endpoint:** `/ws`

| Destination | Description |
|-------------|-------------|
| `/topic/messages` | 실시간 메시지 브로드캐스트 (200ms마다 최대 50건 배치) |
| `/topic/stats` | 2초 주기 버퍼 통계 |

> 현재 데모 모드에서는 실시간 메시지 생성이 없으므로 WebSocket은 비활성 상태입니다.
> 실제 Kafka 소스 연결 시 활성화됩니다.
