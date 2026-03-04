# MessageViewer Architecture

## Overview

MessageViewer는 서비스 간 통신 메시지를 웹 UI에서 조회/검색/추적할 수 있는 디버깅 도구입니다.
Agent-Service 계층 구조 기반으로, Kafka(inter-agent)와 Heap(intra-agent) 메시지를 시각화합니다.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2, Maven multi-module |
| Frontend | React 18, TypeScript, Vite 5 |
| Serialization | Kryo 5 (ThreadLocal pool) |
| Real-time | STOMP over SockJS (WebSocket) |
| UI Libraries | react-window (virtual scroll), react-json-view-lite |

## Project Structure

```
MessageViewer/
├── pom.xml                          # Parent POM (multi-module)
├── docs/                            # 개발 문서
├── viewer-common/                   # 공통 메시지 클래스 + Kryo 코덱
│   └── src/main/java/.../common/
│       ├── command/CommandType.java  # 메시지 커맨드 타입 enum
│       ├── message/
│       │   ├── BaseMessage.java     # 메시지 기본 클래스
│       │   ├── SampleOrderMessage.java
│       │   └── SampleUserMessage.java
│       └── serde/KryoCodec.java     # Kryo 직렬화/역직렬화
│
├── viewer-backend/                  # Spring Boot 백엔드
│   └── src/main/java/.../backend/
│       ├── MessageViewerApplication.java
│       ├── config/                  # WebSocket, CORS 설정
│       ├── source/                  # 메시지 소스 (MessageSource 인터페이스)
│       │   ├── MessageSource.java
│       │   ├── DemoMessageSource.java
│       │   ├── DummyReplaySource.java
│       │   ├── KafkaMessageSource.java
│       │   └── KafkaFileMessageSource.java
│       ├── buffer/
│       │   └── CircularMessageBuffer.java  # 인메모리 링버퍼 (100K)
│       ├── model/                   # DTO
│       │   ├── ViewerMessage.java
│       │   ├── ReplayScenario.java
│       │   ├── PagedResponse.java
│       │   ├── BufferStats.java
│       │   ├── ServiceGraphData.java
│       │   └── MessageFlowData.java
│       ├── service/
│       │   ├── MessageIngestionService.java  # 소스→버퍼→브로드캐스트 파이프라인
│       │   ├── MessageQueryService.java
│       │   └── ReplayScenarioService.java
│       ├── controller/
│       │   ├── MessageRestController.java
│       │   └── ReplayController.java
│       └── util/
│           ├── JsonConverter.java
│           └── RateLimiter.java
│
└── viewer-frontend/                 # React + Vite
    └── src/
        ├── api/                     # REST/WebSocket 클라이언트
        ├── types/message.ts         # TypeScript 타입 정의
        ├── hooks/useMessages.ts     # 메시지 조회 훅
        ├── components/
        │   ├── MessageList.tsx      # 메시지 목록 (virtual scroll)
        │   ├── MessageDetail.tsx    # 메시지 상세 (JSON tree)
        │   ├── FilterBar.tsx        # 필터/검색
        │   ├── ServiceGraph.tsx     # Agent-Service 그래프
        │   ├── MessageFlow.tsx      # messageId 기반 흐름 추적
        │   ├── ReplayView.tsx       # 리플레이 시나리오 뷰
        │   └── ...
        └── styles/index.css
```

## Agent-Service Hierarchy

```
┌─────────────────────┐     Kafka     ┌─────────────────────┐
│     agent-alpha      │ ←──────────→ │     agent-beta       │
│  ┌─────────────────┐ │              │  ┌─────────────────┐ │
│  │ order-service   │←┤─ terminal   │  │ payment-service │←┤─ terminal
│  │ validation-svc  │ │              │  │ billing-service │ │
│  │ routing-service │ │              │  │ ledger-service  │ │
│  └─────────────────┘ │              │  └─────────────────┘ │
└─────────────────────┘              └─────────────────────┘
          ↕ Kafka                              ↕ Kafka
┌─────────────────────┐
│    agent-gamma       │
│  ┌─────────────────┐ │
│  │ inventory-svc   │←┤─ terminal
│  │ warehouse-svc   │ │
│  │ shipping-service│ │
│  └─────────────────┘ │
└─────────────────────┘
```

**Naming Convention**: `{agent-name}:{service-name}` (예: `agent-alpha:order-service`)

- **Inter-agent** (Kafka): 서로 다른 agent의 terminal service 간 통신
- **Intra-agent** (Heap): 같은 agent 내 service 간 통신

## Data Flow

```
MessageSource (Kafka/File/Demo)
    │
    ▼  byte[] (Kryo serialized)
MessageIngestionService
    │  KryoCodec.deserialize() → BaseMessage
    │  JsonConverter.convert() → ViewerMessage
    ▼
CircularMessageBuffer (in-memory ring buffer, 100K capacity)
    │
    ├──→ REST API (paginated query, filter, search)
    ├──→ Service Graph (auto-generated from buffer)
    ├──→ Message Flow (auto-generated from buffer by messageId)
    └──→ WebSocket broadcast (rate-limited: 200ms/50 batch)
```

## Key Design Decisions

1. **In-memory ring buffer**: 디버깅 도구이므로 DB 불필요. 100K건 유지.
2. **Service Graph / Message Flow 자동 생성**: Messages 탭에 메시지만 있으면 Service Graph와 Message Flow는 CircularMessageBuffer에서 자동으로 계산됨.
3. **Replay Scenarios**: 고정된 입력 메시지 세트. 실제 agent 구동 없이 디버깅 가능.
4. **DummyReplaySource**: Replay 입력 메시지를 기반으로 시뮬레이션된 처리 메시지를 버퍼에 생성.
