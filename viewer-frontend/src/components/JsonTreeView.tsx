import { useState } from 'react';

interface JsonTreeViewProps {
  data: unknown;
  name?: string;
  depth?: number;
  defaultExpanded?: number;
}

export function JsonTreeView({ data, name, depth = 0, defaultExpanded = 3 }: JsonTreeViewProps) {
  const [expanded, setExpanded] = useState(depth < defaultExpanded);

  if (data === null) return <span className="jt-null">null</span>;
  if (data === undefined) return <span className="jt-null">undefined</span>;

  if (Array.isArray(data)) {
    const isEmpty = data.length === 0;
    return (
      <div className="jt-node" style={{ marginLeft: depth > 0 ? 16 : 0 }}>
        <span className="jt-toggle" onClick={() => !isEmpty && setExpanded(!expanded)}>
          {!isEmpty && <span className="jt-arrow">{expanded ? '\u25BC' : '\u25B6'}</span>}
          {name !== undefined && <span className="jt-key">{name}: </span>}
          <span className="jt-bracket">{'['}</span>
          {!expanded && <span className="jt-preview"> {data.length} items </span>}
          {(isEmpty || !expanded) && <span className="jt-bracket">{']'}</span>}
        </span>
        {expanded && !isEmpty && (
          <div className="jt-children">
            {data.map((item, i) => (
              <div key={i} className="jt-item">
                <span className="jt-index">[{i}]</span>
                <JsonTreeView data={item} depth={depth + 1} defaultExpanded={defaultExpanded} />
              </div>
            ))}
            <span className="jt-bracket">{']'}</span>
          </div>
        )}
      </div>
    );
  }

  if (typeof data === 'object') {
    const entries = Object.entries(data as Record<string, unknown>);
    const isEmpty = entries.length === 0;
    return (
      <div className="jt-node" style={{ marginLeft: depth > 0 ? 16 : 0 }}>
        <span className="jt-toggle" onClick={() => !isEmpty && setExpanded(!expanded)}>
          {!isEmpty && <span className="jt-arrow">{expanded ? '\u25BC' : '\u25B6'}</span>}
          {name !== undefined && <span className="jt-key">{name}: </span>}
          <span className="jt-bracket">{'{'}</span>
          {!expanded && (
            <span className="jt-preview">
              {' '}{entries.length} fields{' '}
              <span className="jt-preview-keys">
                ({entries.slice(0, 4).map(([k]) => k).join(', ')}{entries.length > 4 ? ', ...' : ''})
              </span>
            </span>
          )}
          {(isEmpty || !expanded) && <span className="jt-bracket">{'}'}</span>}
        </span>
        {expanded && !isEmpty && (
          <div className="jt-children">
            {entries.map(([key, value]) => (
              <div key={key} className="jt-field">
                {isLeaf(value) ? (
                  <div className="jt-leaf">
                    <span className="jt-key">{key}: </span>
                    <JsonTreeView data={value} depth={depth + 1} defaultExpanded={defaultExpanded} />
                  </div>
                ) : (
                  <JsonTreeView data={value} name={key} depth={depth + 1} defaultExpanded={defaultExpanded} />
                )}
              </div>
            ))}
            <span className="jt-bracket">{'}'}</span>
          </div>
        )}
      </div>
    );
  }

  // Primitive values
  if (typeof data === 'string') {
    const isLong = data.length > 80;
    return <span className="jt-string" title={isLong ? data : undefined}>"{isLong ? data.substring(0, 80) + '...' : data}"</span>;
  }
  if (typeof data === 'number') return <span className="jt-number">{data}</span>;
  if (typeof data === 'boolean') return <span className="jt-boolean">{String(data)}</span>;

  return <span className="jt-unknown">{String(data)}</span>;
}

function isLeaf(value: unknown): boolean {
  return value === null || value === undefined || typeof value !== 'object';
}
