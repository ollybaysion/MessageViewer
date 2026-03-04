export interface ViewerMessage {
  id: string;
  messageId: string | null;
  timestamp: string;
  commandType: string;
  sourceService: string;
  targetService: string | null;
  summary: string;
  jsonData: string;
}

export interface MessageFlowData {
  messageId: string;
  steps: ViewerMessage[];
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface BufferStats {
  totalCount: number;
  oldestTimestamp: string | null;
  newestTimestamp: string | null;
  messagesPerSecond: number;
}

export interface ServiceGraphData {
  nodes: ServiceNode[];
  edges: ServiceEdge[];
}

export interface ServiceNode {
  id: string;
  messageCount: number;
}

export interface ServiceEdge {
  source: string;
  target: string;
  count: number;
  topCommandType: string;
}

export interface ReplayScenario {
  id: string;
  name: string;
  description: string;
  inputMessages: ViewerMessage[];
}
