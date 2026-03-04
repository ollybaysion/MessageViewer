import { useState, useEffect, useCallback } from 'react';
import type { MessageFlowData, ViewerMessage } from '../types/message';
import { fetchReplayMessageIds, fetchMessageFlow } from '../api/messageApi';
import { JsonTreeView } from './JsonTreeView';

export function MessageFlow() {
  const [messageIds, setMessageIds] = useState<string[]>([]);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [flowData, setFlowData] = useState<MessageFlowData | null>(null);
  const [loading, setLoading] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');

  // Load message IDs from replay scenarios (fixed set, no periodic refresh needed)
  useEffect(() => {
    fetchReplayMessageIds()
      .then(setMessageIds)
      .catch((err) => console.error('Failed to load message IDs:', err));
  }, []);

  const selectMessageId = useCallback((id: string) => {
    setSelectedId(id);
    setLoading(true);
    fetchMessageFlow(id)
      .then(setFlowData)
      .catch((err) => console.error('Failed to load flow:', err))
      .finally(() => setLoading(false));
  }, []);

  const filteredIds = searchTerm
    ? messageIds.filter((id) => id.toLowerCase().includes(searchTerm.toLowerCase()))
    : messageIds;

  return (
    <div className="message-flow">
      <div className="flow-sidebar">
        <div className="flow-sidebar-header">
          <h3>Message IDs</h3>
          <input
            className="flow-search"
            type="text"
            placeholder="Search ID..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>
        <div className="flow-id-list">
          {filteredIds.length === 0 && (
            <div className="flow-empty">No message IDs found</div>
          )}
          {filteredIds.map((id) => (
            <div
              key={id}
              className={`flow-id-item ${selectedId === id ? 'selected' : ''}`}
              onClick={() => selectMessageId(id)}
            >
              <span className="flow-id-text">{id}</span>
            </div>
          ))}
        </div>
      </div>

      <div className="flow-main">
        {!selectedId && (
          <div className="flow-placeholder">
            Select a Message ID to view its flow across services
          </div>
        )}

        {selectedId && loading && (
          <div className="flow-placeholder">Loading flow...</div>
        )}

        {selectedId && !loading && flowData && (
          <FlowVisualization flow={flowData} />
        )}
      </div>
    </div>
  );
}

function FlowVisualization({ flow }: { flow: MessageFlowData }) {
  const [expandedStep, setExpandedStep] = useState<number | null>(null);

  if (flow.steps.length === 0) {
    return <div className="flow-placeholder">No messages found for this ID</div>;
  }

  return (
    <div className="flow-visualization">
      <div className="flow-header">
        <h3>Message Flow: <span className="flow-mid">{flow.messageId}</span></h3>
        <span className="flow-step-count">{flow.steps.length} hop{flow.steps.length !== 1 ? 's' : ''}</span>
      </div>

      <div className="flow-timeline">
        {flow.steps.map((step, i) => (
          <FlowStep
            key={step.id}
            step={step}
            index={i}
            total={flow.steps.length}
            isExpanded={expandedStep === i}
            onToggle={() => setExpandedStep(expandedStep === i ? null : i)}
          />
        ))}
      </div>
    </div>
  );
}

function FlowStep({ step, index, total, isExpanded, onToggle }: {
  step: ViewerMessage;
  index: number;
  total: number;
  isExpanded: boolean;
  onToggle: () => void;
}) {
  const time = new Date(step.timestamp).toLocaleTimeString('en-US', { hour12: false, fractionalSecondDigits: 3 });

  let parsedJson: unknown = null;
  try {
    parsedJson = JSON.parse(step.jsonData);
  } catch {
    parsedJson = step.jsonData;
  }

  return (
    <div className="flow-step">
      <div className="flow-step-line">
        <div className={`flow-step-dot ${index === 0 ? 'first' : ''} ${index === total - 1 ? 'last' : ''}`} />
        {index < total - 1 && <div className="flow-step-connector" />}
      </div>

      <div className="flow-step-content" onClick={onToggle}>
        <div className="flow-step-header">
          <div className="flow-step-services">
            <span className="flow-service source">{step.sourceService}</span>
            <span className="flow-arrow">&rarr;</span>
            <span className="flow-service target">{step.targetService ?? '?'}</span>
          </div>
          <span className="flow-step-cmd">{step.commandType}</span>
          <span className="flow-step-time">{time}</span>
        </div>

        {isExpanded && (
          <div className="flow-step-detail">
            <JsonTreeView data={parsedJson} defaultExpanded={2} />
          </div>
        )}
      </div>
    </div>
  );
}
