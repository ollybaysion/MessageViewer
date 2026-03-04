import type { BufferStats } from '../types/message';

interface ConnectionStatusProps {
  connected: boolean;
  stats: BufferStats | null;
}

export function ConnectionStatus({ connected, stats }: ConnectionStatusProps) {
  return (
    <div className="connection-status">
      <span className={`status-dot ${connected ? 'connected' : 'disconnected'}`} />
      <span className="status-text">
        {connected ? 'Connected' : 'Disconnected'}
      </span>
      {stats && (
        <>
          <span className="status-stat">
            Buffer: {stats.totalCount.toLocaleString()}
          </span>
          <span className="status-stat">
            {stats.messagesPerSecond.toFixed(1)} msg/s
          </span>
        </>
      )}
    </div>
  );
}
