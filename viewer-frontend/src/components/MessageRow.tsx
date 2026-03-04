import type { ViewerMessage } from '../types/message';

interface MessageRowProps {
  message: ViewerMessage;
  isSelected: boolean;
  onClick: () => void;
}

function formatTimestamp(ts: string): string {
  const date = new Date(ts);
  return date.toLocaleTimeString('en-US', {
    hour12: false,
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    fractionalSecondDigits: 3,
  } as Intl.DateTimeFormatOptions);
}

export function MessageRow({ message, isSelected, onClick }: MessageRowProps) {
  return (
    <div
      className={`message-row ${isSelected ? 'selected' : ''}`}
      onClick={onClick}
    >
      <span className="msg-time">{formatTimestamp(message.timestamp)}</span>
      <span className={`msg-type badge-${message.commandType?.toLowerCase().split('_')[0] || 'unknown'}`}>
        {message.commandType}
      </span>
      <span className="msg-service">{message.sourceService}</span>
      <span className="msg-summary">{message.summary}</span>
    </div>
  );
}
