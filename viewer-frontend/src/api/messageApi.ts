import type { PagedResponse, ViewerMessage, BufferStats, ServiceGraphData, MessageFlowData, ReplayScenario } from '../types/message';

const BASE_URL = '/api/messages';

export async function fetchMessages(
  page: number = 0,
  size: number = 50,
  commandType?: string,
  keyword?: string,
  order: string = 'DESC'
): Promise<PagedResponse<ViewerMessage>> {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
    order,
  });
  if (commandType) params.set('commandType', commandType);
  if (keyword) params.set('keyword', keyword);

  const res = await fetch(`${BASE_URL}?${params}`);
  if (!res.ok) throw new Error(`Failed to fetch messages: ${res.status}`);
  return res.json();
}

export async function fetchMessageById(id: string): Promise<ViewerMessage> {
  const res = await fetch(`${BASE_URL}/${id}`);
  if (!res.ok) throw new Error(`Failed to fetch message: ${res.status}`);
  return res.json();
}

export async function fetchCommandTypes(): Promise<string[]> {
  const res = await fetch(`${BASE_URL}/command-types`);
  if (!res.ok) throw new Error(`Failed to fetch command types: ${res.status}`);
  return res.json();
}

export async function fetchStats(): Promise<BufferStats> {
  const res = await fetch(`${BASE_URL}/stats`);
  if (!res.ok) throw new Error(`Failed to fetch stats: ${res.status}`);
  return res.json();
}

export async function fetchServiceGraph(): Promise<ServiceGraphData> {
  const res = await fetch(`${BASE_URL}/service-graph`);
  if (!res.ok) throw new Error(`Failed to fetch service graph: ${res.status}`);
  return res.json();
}

export async function fetchMessageIds(limit: number = 100): Promise<string[]> {
  const res = await fetch(`${BASE_URL}/message-ids?limit=${limit}`);
  if (!res.ok) throw new Error(`Failed to fetch message IDs: ${res.status}`);
  return res.json();
}

export async function fetchMessageFlow(messageId: string): Promise<MessageFlowData> {
  const res = await fetch(`${BASE_URL}/flow/${encodeURIComponent(messageId)}`);
  if (!res.ok) throw new Error(`Failed to fetch message flow: ${res.status}`);
  return res.json();
}

export async function fetchReplayScenarios(): Promise<ReplayScenario[]> {
  const res = await fetch('/api/replay/scenarios');
  if (!res.ok) throw new Error(`Failed to fetch replay scenarios: ${res.status}`);
  return res.json();
}

export async function fetchReplayMessageIds(): Promise<string[]> {
  const res = await fetch('/api/replay/message-ids');
  if (!res.ok) throw new Error(`Failed to fetch replay message IDs: ${res.status}`);
  return res.json();
}

export async function fetchReplayScenario(id: string): Promise<ReplayScenario> {
  const res = await fetch(`/api/replay/scenarios/${encodeURIComponent(id)}`);
  if (!res.ok) throw new Error(`Failed to fetch replay scenario: ${res.status}`);
  return res.json();
}
