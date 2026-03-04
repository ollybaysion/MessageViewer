package com.messageviewer.backend.model;

import java.util.List;

public class ServiceGraphData {

    private List<ServiceNode> nodes;
    private List<ServiceEdge> edges;

    public ServiceGraphData(List<ServiceNode> nodes, List<ServiceEdge> edges) {
        this.nodes = nodes;
        this.edges = edges;
    }

    public List<ServiceNode> getNodes() { return nodes; }
    public List<ServiceEdge> getEdges() { return edges; }

    public static class ServiceNode {
        private String id;
        private long messageCount;

        public ServiceNode(String id, long messageCount) {
            this.id = id;
            this.messageCount = messageCount;
        }

        public String getId() { return id; }
        public long getMessageCount() { return messageCount; }
    }

    public static class ServiceEdge {
        private String source;
        private String target;
        private long count;
        private String topCommandType;

        public ServiceEdge(String source, String target, long count, String topCommandType) {
            this.source = source;
            this.target = target;
            this.count = count;
            this.topCommandType = topCommandType;
        }

        public String getSource() { return source; }
        public String getTarget() { return target; }
        public long getCount() { return count; }
        public String getTopCommandType() { return topCommandType; }
    }
}
