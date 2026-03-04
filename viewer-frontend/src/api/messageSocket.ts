import { Client } from '@stomp/stompjs';
import type { ViewerMessage, BufferStats } from '../types/message';

type MessageCallback = (messages: ViewerMessage[]) => void;
type StatsCallback = (stats: BufferStats) => void;
type ConnectionCallback = (connected: boolean) => void;

export class MessageSocket {
  private client: Client;
  private onMessages?: MessageCallback;
  private onStats?: StatsCallback;
  private onConnection?: ConnectionCallback;

  constructor() {
    const wsProto = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${wsProto}//${window.location.host}/ws/websocket`;

    this.client = new Client({
      brokerURL: wsUrl,
      reconnectDelay: 3000,
      onConnect: () => {
        this.onConnection?.(true);
        this.client.subscribe('/topic/messages', (message) => {
          try {
            const data: ViewerMessage[] = JSON.parse(message.body);
            this.onMessages?.(data);
          } catch (e) {
            console.error('Failed to parse message:', e);
          }
        });
        this.client.subscribe('/topic/stats', (message) => {
          try {
            const data: BufferStats = JSON.parse(message.body);
            this.onStats?.(data);
          } catch (e) {
            console.error('Failed to parse stats:', e);
          }
        });
      },
      onDisconnect: () => {
        this.onConnection?.(false);
      },
      onStompError: (frame) => {
        console.error('STOMP error:', frame.headers['message']);
        this.onConnection?.(false);
      },
      onWebSocketError: () => {
        this.onConnection?.(false);
      },
    });
  }

  connect(
    onMessages: MessageCallback,
    onStats: StatsCallback,
    onConnection: ConnectionCallback
  ) {
    this.onMessages = onMessages;
    this.onStats = onStats;
    this.onConnection = onConnection;
    this.client.activate();
  }

  disconnect() {
    this.client.deactivate();
  }
}
