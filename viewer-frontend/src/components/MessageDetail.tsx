import { useState, useEffect } from 'react';
import type { ViewerMessage } from '../types/message';
import { fetchMessageById } from '../api/messageApi';
import { JsonTreeView } from './JsonTreeView';

interface MessageDetailProps {
  messageId: string | null;
  onClose: () => void;
}

export function MessageDetail({ messageId, onClose }: MessageDetailProps) {
  const [message, setMessage] = useState<ViewerMessage | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!messageId) {
      setMessage(null);
      return;
    }

    setLoading(true);
    fetchMessageById(messageId)
      .then(setMessage)
      .catch((err) => console.error('Failed to load message detail:', err))
      .finally(() => setLoading(false));
  }, [messageId]);

  if (!messageId) return null;

  let parsedData: unknown = null;
  if (message?.jsonData) {
    try {
      parsedData = JSON.parse(message.jsonData);
    } catch {
      parsedData = message.jsonData;
    }
  }

  return (
    <div className="message-detail">
      <div className="detail-header">
        <h3>Message Detail</h3>
        <div className="detail-header-actions">
          {message && (
            <button
              className="detail-copy-btn"
              onClick={() => navigator.clipboard.writeText(message.jsonData)}
              title="Copy JSON"
            >
              Copy
            </button>
          )}
          <button onClick={onClose} className="detail-close">&times;</button>
        </div>
      </div>
      {loading ? (
        <div className="detail-loading">Loading...</div>
      ) : message ? (
        <div className="detail-content">
          <div className="detail-meta">
            <div className="detail-meta-row">
              <span className="detail-label">ID</span>
              <span className="detail-value mono">{message.id}</span>
            </div>
            <div className="detail-meta-row">
              <span className="detail-label">Time</span>
              <span className="detail-value">{new Date(message.timestamp).toLocaleString()}</span>
            </div>
            <div className="detail-meta-row">
              <span className="detail-label">Command</span>
              <span className={`detail-value msg-type badge-${message.commandType?.toLowerCase().split('_')[0] || 'unknown'}`}>
                {message.commandType}
              </span>
            </div>
            <div className="detail-meta-row">
              <span className="detail-label">Service</span>
              <span className="detail-value service">{message.sourceService}</span>
            </div>
          </div>
          <div className="detail-json">
            <div className="detail-json-header">
              <h4>Data</h4>
            </div>
            <div className="detail-json-body">
              <JsonTreeView data={parsedData} defaultExpanded={4} />
            </div>
          </div>
        </div>
      ) : (
        <div className="detail-error">Message not found</div>
      )}
    </div>
  );
}
