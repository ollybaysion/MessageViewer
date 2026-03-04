import { useCallback, useRef } from 'react';
import type { ViewerMessage } from '../types/message';
import { MessageRow } from './MessageRow';

interface MessageListProps {
  messages: ViewerMessage[];
  selectedId: string | null;
  onSelect: (id: string) => void;
  onLoadMore: () => void;
  loading: boolean;
  totalElements: number;
}

export function MessageList({
  messages,
  selectedId,
  onSelect,
  onLoadMore,
  loading,
  totalElements,
}: MessageListProps) {
  const containerRef = useRef<HTMLDivElement>(null);

  const handleScroll = useCallback(() => {
    const el = containerRef.current;
    if (!el || loading) return;
    if (el.scrollTop + el.clientHeight >= el.scrollHeight - 100) {
      onLoadMore();
    }
  }, [loading, onLoadMore]);

  if (messages.length === 0 && !loading) {
    return <div className="message-list-empty">No messages found</div>;
  }

  return (
    <div className="message-list-container">
      <div className="message-list-header">
        <span className="msg-time">Time</span>
        <span className="msg-type">Command Type</span>
        <span className="msg-service">Service</span>
        <span className="msg-summary">Summary</span>
      </div>
      <div
        ref={containerRef}
        className="message-list-scroll"
        onScroll={handleScroll}
      >
        {messages.map((message) => (
          <MessageRow
            key={message.id}
            message={message}
            isSelected={message.id === selectedId}
            onClick={() => onSelect(message.id)}
          />
        ))}
      </div>
      {loading && <div className="loading-indicator">Loading...</div>}
      <div className="message-count">
        Showing {messages.length} of {totalElements.toLocaleString()} messages
      </div>
    </div>
  );
}
