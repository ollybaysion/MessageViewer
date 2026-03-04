import { useState, useEffect } from 'react';
import type { ReplayScenario, ViewerMessage } from '../types/message';
import { fetchReplayScenarios } from '../api/messageApi';
import { JsonTreeView } from './JsonTreeView';

export function ReplayView() {
  const [scenarios, setScenarios] = useState<ReplayScenario[]>([]);
  const [selectedScenario, setSelectedScenario] = useState<ReplayScenario | null>(null);
  const [selectedMsg, setSelectedMsg] = useState<ViewerMessage | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchReplayScenarios()
      .then((data) => { setScenarios(data); setLoading(false); })
      .catch((err) => { console.error('Failed to load scenarios:', err); setLoading(false); });
  }, []);

  if (loading) {
    return <div className="replay-loading">Loading replay scenarios...</div>;
  }

  let parsedData: unknown = null;
  if (selectedMsg?.jsonData) {
    try {
      parsedData = JSON.parse(selectedMsg.jsonData);
    } catch {
      parsedData = selectedMsg.jsonData;
    }
  }

  return (
    <div className="replay-view">
      <div className="replay-sidebar">
        <div className="replay-sidebar-header">
          <h3>Replay Scenarios</h3>
        </div>
        <div className="replay-scenario-list">
          {scenarios.map((s) => (
            <div
              key={s.id}
              className={`replay-scenario-item ${selectedScenario?.id === s.id ? 'selected' : ''}`}
              onClick={() => { setSelectedScenario(s); setSelectedMsg(null); }}
            >
              <div className="replay-scenario-name">{s.name}</div>
              <div className="replay-scenario-count">{s.inputMessages.length} messages</div>
            </div>
          ))}
        </div>
      </div>

      <div className="replay-main">
        {!selectedScenario && (
          <div className="replay-placeholder">
            Select a replay scenario to view the fixed Kafka input messages
          </div>
        )}

        {selectedScenario && (
          <div className="replay-detail">
            <div className="replay-detail-header">
              <div>
                <h3>{selectedScenario.name}</h3>
                <p className="replay-description">{selectedScenario.description}</p>
              </div>
              <span className="replay-msg-count">{selectedScenario.inputMessages.length} input messages</span>
            </div>

            <div className="replay-input-timeline">
              {selectedScenario.inputMessages.map((msg, i) => (
                <ReplayInputStep
                  key={`${msg.id}-${i}`}
                  msg={msg}
                  index={i}
                  total={selectedScenario.inputMessages.length}
                  selected={selectedMsg?.id === msg.id}
                  onSelect={() => setSelectedMsg(selectedMsg?.id === msg.id ? null : msg)}
                />
              ))}
            </div>
          </div>
        )}
      </div>

      {selectedMsg && (
        <div className="message-detail">
          <div className="detail-header">
            <h3>Message Detail</h3>
            <div className="detail-header-actions">
              <button
                className="detail-copy-btn"
                onClick={() => navigator.clipboard.writeText(selectedMsg.jsonData)}
                title="Copy JSON"
              >
                Copy
              </button>
              <button onClick={() => setSelectedMsg(null)} className="detail-close">&times;</button>
            </div>
          </div>
          <div className="detail-content">
            <div className="detail-meta">
              <div className="detail-meta-row">
                <span className="detail-label">Message ID</span>
                <span className="detail-value mono">{selectedMsg.messageId}</span>
              </div>
              <div className="detail-meta-row">
                <span className="detail-label">Time</span>
                <span className="detail-value">{new Date(selectedMsg.timestamp).toLocaleString()}</span>
              </div>
              <div className="detail-meta-row">
                <span className="detail-label">Command</span>
                <span className={`detail-value msg-type badge-${selectedMsg.commandType?.toLowerCase().split('_')[0] || 'unknown'}`}>
                  {selectedMsg.commandType}
                </span>
              </div>
              <div className="detail-meta-row">
                <span className="detail-label">Source</span>
                <span className="detail-value service">{selectedMsg.sourceService}</span>
              </div>
              <div className="detail-meta-row">
                <span className="detail-label">Target</span>
                <span className="detail-value service">{selectedMsg.targetService}</span>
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
        </div>
      )}
    </div>
  );
}

function ReplayInputStep({ msg, index, total, selected, onSelect }: {
  msg: ViewerMessage; index: number; total: number; selected: boolean; onSelect: () => void;
}) {
  const srcAgent = msg.sourceService.split(':')[0] ?? '';
  const tgtAgent = (msg.targetService ?? '').split(':')[0] ?? '';
  const isInterAgent = srcAgent !== tgtAgent;

  return (
    <div className={`replay-step ${selected ? 'selected' : ''}`} onClick={onSelect}>
      <div className="flow-step-line">
        <div className={`flow-step-dot ${index === 0 ? 'first' : ''} ${index === total - 1 ? 'last' : ''}`} />
        {index < total - 1 && <div className="flow-step-connector" />}
      </div>

      <div className="replay-step-card">
        <div className="replay-step-top">
          <span className="replay-input-idx">{index + 1}</span>
          <span className="replay-input-mid">{msg.messageId}</span>
          {isInterAgent
            ? <span className="replay-badge-kafka">kafka</span>
            : <span className="replay-badge-heap">heap</span>
          }
        </div>
        <div className="replay-step-route">
          <span className="flow-service source">{msg.sourceService}</span>
          <span className="flow-arrow">&rarr;</span>
          <span className="flow-service target">{msg.targetService}</span>
        </div>
        <div className="replay-step-bottom">
          <span className="flow-step-cmd">{msg.commandType}</span>
          <span className="replay-step-time">{new Date(msg.timestamp).toLocaleTimeString()}</span>
        </div>
      </div>
    </div>
  );
}
