# UI Tabs Guide

## Tab Overview

| Tab | 데이터 소스 | 자동 생성 여부 | 설명 |
|-----|-----------|------------|------|
| Messages | CircularMessageBuffer | - | 버퍼 내 전체 메시지 조회/검색/필터 |
| Service Graph | CircularMessageBuffer | **자동** (Messages 기반) | Agent-Service 관계 시각화 |
| Message Flow | CircularMessageBuffer | **자동** (Messages 기반) | messageId별 흐름 추적 |
| Replay | ReplayScenarioService | 별도 제공 필요 | 고정 입력 시나리오 |

### 자동 생성 관계

Messages 탭에 데이터만 있으면 Service Graph와 Message Flow는 별도 작업 없이 자동 생성됩니다.

```
Messages 탭 (CircularMessageBuffer)
    │
    ├── Service Graph: buffer.getServiceGraph()
    │   - sourceService/targetService에서 노드 추출
    │   - source→target 쌍에서 엣지 추출
    │   - agent 그룹핑은 프론트엔드에서 콜론 기준 분리
    │
    └── Message Flow: buffer.getMessageFlow(messageId)
        - 동일 messageId를 가진 메시지를 시간순 정렬
        - Message ID 목록은 /api/replay/message-ids에서 제공
```

## Messages Tab

### 기능
- 페이징 메시지 목록 (react-window 가상 스크롤)
- CommandType 필터 (드롭다운)
- 키워드 검색 (summary/jsonData)
- 시간 정렬 (ASC/DESC)
- 메시지 클릭 → 하단 상세 패널 (JSON 트리 뷰)

### 메시지 제공 방법
1. `MessageSource` 구현체가 byte[]를 전달
2. `MessageIngestionService`가 역직렬화 → ViewerMessage 변환 → 버퍼 적재
3. 또는 `DummyReplaySource`처럼 직접 `CircularMessageBuffer.add()` 호출

## Service Graph Tab

### 기능
- Agent 그룹 박스 (점선 테두리)
- Agent 내 Service 노드 (원형)
- Heap 연결: 파란 실선 (같은 agent 내)
- Kafka 연결: 주황 점선 (다른 agent 간)
- 엣지 위에 메시지 수 표시
- 하단 범례

### 자동 생성 로직
`CircularMessageBuffer.getServiceGraph()`:
```
1. 버퍼의 모든 메시지를 순회
2. sourceService, targetService에서 고유 노드 추출, 메시지 수 카운트
3. (source, target) 쌍에서 엣지 추출, 메시지 수와 대표 commandType 계산
4. ServiceGraphData { nodes, edges } 반환
```

프론트엔드(`ServiceGraph.tsx`):
```
1. 노드의 id를 콜론으로 split → agent/service 분리
2. agent별로 그룹핑하여 박스 배치
3. edge의 source/target agent가 같으면 Heap(파란), 다르면 Kafka(주황)
```

## Message Flow Tab

### 기능
- 왼쪽: messageId 목록 (검색 가능)
- 오른쪽: 선택된 messageId의 메시지 흐름 (타임라인)
- 각 스텝 클릭 시 JSON 트리 확장

### 자동 생성 로직
- messageId 목록: `/api/replay/message-ids` (Replay 시나리오의 모든 고유 messageId)
- 흐름 데이터: `/api/messages/flow/{messageId}` (버퍼에서 해당 messageId의 메시지를 시간순 정렬)
- DummyReplaySource가 생성한 시뮬레이션 메시지도 같은 messageId를 공유하므로 흐름에 포함됨

## Replay Tab

### 기능
- 왼쪽: 시나리오 목록
- 중앙: 선택된 시나리오의 입력 메시지 타임라인
  - 각 메시지에 Kafka/Heap 뱃지 표시
  - 메시지 순번, messageId, source→target, commandType 표시
- 하단: 선택된 메시지 상세 (JSON 트리 뷰)

### 메시지 제공 방법
`ReplayScenarioService`에서 시나리오와 `List<ViewerMessage>`를 제공합니다.

**실제 환경에서의 제공 방식:**
1. Kafka 리플레이 파일(`.dat`)을 읽어서 Kryo 역직렬화
2. 역직렬화된 메시지를 `ViewerMessage`로 변환
3. `ReplayScenario` 객체 생성하여 등록

```java
// 예시: 파일에서 시나리오 로드
List<ViewerMessage> messages = kafkaFile.stream()
    .map(bytes -> kryoCodec.deserialize(bytes))
    .map(base -> jsonConverter.convert((BaseMessage) base))
    .collect(Collectors.toList());

ReplayScenario scenario = new ReplayScenario(
    "scenario-id",
    "Scenario Name",
    "Description",
    messages
);
```
