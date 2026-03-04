import { useState, useEffect, useMemo } from 'react';
import type { ServiceGraphData, ServiceNode, ServiceEdge } from '../types/message';
import { fetchServiceGraph } from '../api/messageApi';

const SVG_WIDTH = 1100;
const SVG_HEIGHT = 600;
const NODE_RADIUS = 28;
const AGENT_PADDING = 30;
const AGENT_COLORS = ['#7fdbca', '#a78bfa', '#fca5a5', '#86efac', '#fcd34d', '#93c5fd'];

interface ParsedService {
  agent: string;
  service: string;
  fullId: string;
}

interface AgentGroup {
  agent: string;
  services: ParsedService[];
  color: string;
  // layout
  cx: number;
  cy: number;
  rx: number;
  ry: number;
}

interface NodePosition {
  id: string;
  agent: string;
  service: string;
  x: number;
  y: number;
  messageCount: number;
  color: string;
}

function parseServiceId(id: string): ParsedService {
  const colonIdx = id.indexOf(':');
  if (colonIdx > 0) {
    return { agent: id.substring(0, colonIdx), service: id.substring(colonIdx + 1), fullId: id };
  }
  return { agent: '', service: id, fullId: id };
}

function layoutAgentsAndServices(nodes: ServiceNode[]): { agents: AgentGroup[]; positions: NodePosition[] } {
  // Group nodes by agent
  const agentMap = new Map<string, { parsed: ParsedService; node: ServiceNode }[]>();
  for (const node of nodes) {
    const parsed = parseServiceId(node.id);
    const key = parsed.agent || '__standalone__';
    if (!agentMap.has(key)) agentMap.set(key, []);
    agentMap.get(key)!.push({ parsed, node });
  }

  const agentNames = Array.from(agentMap.keys());
  const agentCount = agentNames.length;
  const agents: AgentGroup[] = [];
  const positions: NodePosition[] = [];

  // Layout agents in a row (horizontal)
  const totalWidth = SVG_WIDTH - 80;
  const agentWidth = Math.min(300, totalWidth / agentCount - 20);
  const startX = (SVG_WIDTH - (agentCount * agentWidth + (agentCount - 1) * 20)) / 2 + agentWidth / 2;

  agentNames.forEach((agentName, agentIdx) => {
    const members = agentMap.get(agentName)!;
    const color = AGENT_COLORS[agentIdx % AGENT_COLORS.length];
    const cx = startX + agentIdx * (agentWidth + 20);
    const cy = SVG_HEIGHT / 2;

    // Layout services vertically within agent
    const serviceCount = members.length;
    const serviceSpacing = Math.min(70, (SVG_HEIGHT - 160) / Math.max(1, serviceCount));
    const serviceStartY = cy - ((serviceCount - 1) * serviceSpacing) / 2;

    members.forEach((m, sIdx) => {
      positions.push({
        id: m.parsed.fullId,
        agent: m.parsed.agent,
        service: m.parsed.service,
        x: cx,
        y: serviceStartY + sIdx * serviceSpacing,
        messageCount: m.node.messageCount,
        color,
      });
    });

    // Agent bounding ellipse
    const rx = agentWidth / 2;
    const ry = Math.max(80, serviceCount * serviceSpacing / 2 + AGENT_PADDING + 20);

    agents.push({
      agent: agentName === '__standalone__' ? 'standalone' : agentName,
      services: members.map((m) => m.parsed),
      color,
      cx,
      cy,
      rx,
      ry,
    });
  });

  return { agents, positions };
}

function isInterAgent(sourceId: string, targetId: string): boolean {
  const s = parseServiceId(sourceId);
  const t = parseServiceId(targetId);
  return s.agent !== t.agent;
}

function EdgeArrow({ from, to, edge, maxCount, isKafka }: {
  from: NodePosition;
  to: NodePosition;
  edge: ServiceEdge;
  maxCount: number;
  isKafka: boolean;
}) {
  const dx = to.x - from.x;
  const dy = to.y - from.y;
  const dist = Math.sqrt(dx * dx + dy * dy);
  if (dist === 0) return null;

  const ux = dx / dist;
  const uy = dy / dist;

  const startX = from.x + ux * (NODE_RADIUS + 4);
  const startY = from.y + uy * (NODE_RADIUS + 4);
  const endX = to.x - ux * (NODE_RADIUS + 12);
  const endY = to.y - uy * (NODE_RADIUS + 12);

  // Curve for bidirectional edges
  const curveFactor = isKafka ? 20 : 12;
  const perpX = -uy * curveFactor;
  const perpY = ux * curveFactor;
  const midX = (startX + endX) / 2 + perpX;
  const midY = (startY + endY) / 2 + perpY;

  const thickness = 1.5 + (edge.count / maxCount) * 3.5;
  const opacity = 0.4 + (edge.count / maxCount) * 0.5;
  const strokeColor = isKafka ? '#e8a838' : '#4a6fa5';
  const markerId = isKafka ? 'arrowhead-kafka' : 'arrowhead-heap';

  const path = `M ${startX} ${startY} Q ${midX} ${midY} ${endX} ${endY}`;

  return (
    <g>
      <path
        d={path}
        fill="none"
        stroke={strokeColor}
        strokeWidth={thickness}
        opacity={opacity}
        strokeDasharray={isKafka ? '6 3' : 'none'}
        markerEnd={`url(#${markerId})`}
      />
      <text
        x={midX}
        y={midY - 6}
        textAnchor="middle"
        fill="#888"
        fontSize="10"
        fontFamily="monospace"
      >
        {edge.count.toLocaleString()}
      </text>
      {isKafka && (
        <text
          x={midX}
          y={midY + 7}
          textAnchor="middle"
          fill="#e8a838"
          fontSize="8"
          fontFamily="monospace"
          fontWeight="600"
        >
          kafka
        </text>
      )}
    </g>
  );
}

function ServiceNodeCircle({ node, isHovered, onHover, onLeave }: {
  node: NodePosition;
  isHovered: boolean;
  onHover: () => void;
  onLeave: () => void;
}) {
  const scale = isHovered ? 1.1 : 1;
  const displayName = node.service.replace('-service', '');

  return (
    <g
      transform={`translate(${node.x}, ${node.y}) scale(${scale})`}
      onMouseEnter={onHover}
      onMouseLeave={onLeave}
      style={{ cursor: 'pointer' }}
    >
      <circle
        r={NODE_RADIUS}
        fill={isHovered ? node.color + '33' : '#16213e'}
        stroke={node.color}
        strokeWidth={isHovered ? 3 : 2}
      />
      <text
        textAnchor="middle"
        dy="-4"
        fill={node.color}
        fontSize="11"
        fontWeight="600"
        fontFamily="sans-serif"
      >
        {displayName}
      </text>
      <text
        textAnchor="middle"
        dy="10"
        fill="#888"
        fontSize="9"
        fontFamily="monospace"
      >
        {node.messageCount.toLocaleString()}
      </text>
    </g>
  );
}

function AgentBoundary({ group }: { group: AgentGroup }) {
  return (
    <g>
      <rect
        x={group.cx - group.rx}
        y={group.cy - group.ry}
        width={group.rx * 2}
        height={group.ry * 2}
        rx={12}
        ry={12}
        fill={group.color + '08'}
        stroke={group.color + '44'}
        strokeWidth={1.5}
        strokeDasharray="4 2"
      />
      <text
        x={group.cx}
        y={group.cy - group.ry + 18}
        textAnchor="middle"
        fill={group.color}
        fontSize="12"
        fontWeight="700"
        fontFamily="sans-serif"
      >
        {group.agent}
      </text>
    </g>
  );
}

export function ServiceGraph() {
  const [graphData, setGraphData] = useState<ServiceGraphData | null>(null);
  const [hoveredNode, setHoveredNode] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    const load = () => {
      fetchServiceGraph()
        .then((data) => { if (active) { setGraphData(data); setLoading(false); } })
        .catch((err) => { console.error('Failed to load service graph:', err); if (active) setLoading(false); });
    };
    load();
    const interval = setInterval(load, 3000);
    return () => { active = false; clearInterval(interval); };
  }, []);

  const { agents, positions } = useMemo(() => {
    if (!graphData) return { agents: [], positions: [] };
    return layoutAgentsAndServices(graphData.nodes);
  }, [graphData]);

  const nodeMap = useMemo(() => {
    const map = new Map<string, NodePosition>();
    for (const n of positions) map.set(n.id, n);
    return map;
  }, [positions]);

  const maxEdgeCount = useMemo(() => {
    if (!graphData) return 1;
    return Math.max(1, ...graphData.edges.map((e) => e.count));
  }, [graphData]);

  if (loading) {
    return <div className="graph-loading">Loading service graph...</div>;
  }

  if (!graphData || graphData.nodes.length === 0) {
    return <div className="graph-empty">No service data available yet</div>;
  }

  const highlightedEdges = hoveredNode
    ? new Set(graphData.edges.filter((e) => e.source === hoveredNode || e.target === hoveredNode).map((e) => `${e.source}->${e.target}`))
    : null;

  return (
    <div className="service-graph">
      <svg width="100%" height="100%" viewBox={`0 0 ${SVG_WIDTH} ${SVG_HEIGHT}`}>
        <defs>
          <marker id="arrowhead-heap" markerWidth="8" markerHeight="6" refX="7" refY="3" orient="auto">
            <polygon points="0 0, 8 3, 0 6" fill="#4a6fa5" />
          </marker>
          <marker id="arrowhead-kafka" markerWidth="8" markerHeight="6" refX="7" refY="3" orient="auto">
            <polygon points="0 0, 8 3, 0 6" fill="#e8a838" />
          </marker>
        </defs>

        {/* Agent boundaries */}
        {agents.map((group) => (
          <AgentBoundary key={group.agent} group={group} />
        ))}

        {/* Edges */}
        {graphData.edges.map((edge) => {
          const from = nodeMap.get(edge.source);
          const to = nodeMap.get(edge.target);
          if (!from || !to) return null;
          const key = `${edge.source}->${edge.target}`;
          const dimmed = highlightedEdges && !highlightedEdges.has(key);
          const kafka = isInterAgent(edge.source, edge.target);
          return (
            <g key={key} opacity={dimmed ? 0.15 : 1}>
              <EdgeArrow from={from} to={to} edge={edge} maxCount={maxEdgeCount} isKafka={kafka} />
            </g>
          );
        })}

        {/* Nodes */}
        {positions.map((node) => (
          <ServiceNodeCircle
            key={node.id}
            node={node}
            isHovered={hoveredNode === node.id}
            onHover={() => setHoveredNode(node.id)}
            onLeave={() => setHoveredNode(null)}
          />
        ))}

        {/* Legend */}
        <g transform={`translate(20, ${SVG_HEIGHT - 50})`}>
          <line x1="0" y1="0" x2="30" y2="0" stroke="#4a6fa5" strokeWidth="2" />
          <text x="36" y="4" fill="#888" fontSize="11" fontFamily="sans-serif">Heap (intra-agent)</text>
          <line x1="0" y1="18" x2="30" y2="18" stroke="#e8a838" strokeWidth="2" strokeDasharray="6 3" />
          <text x="36" y="22" fill="#888" fontSize="11" fontFamily="sans-serif">Kafka (inter-agent)</text>
        </g>
      </svg>
    </div>
  );
}
