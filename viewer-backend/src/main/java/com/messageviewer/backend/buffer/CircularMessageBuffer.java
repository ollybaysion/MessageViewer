package com.messageviewer.backend.buffer;

import com.messageviewer.backend.model.BufferStats;
import com.messageviewer.backend.model.PagedResponse;
import com.messageviewer.backend.model.ServiceGraphData;
import com.messageviewer.backend.model.ViewerMessage;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CircularMessageBuffer {

    private final int maxCapacity;
    private final ConcurrentLinkedDeque<ViewerMessage> buffer = new ConcurrentLinkedDeque<>();
    private final AtomicLong totalReceived = new AtomicLong(0);
    private volatile Instant firstMessageTime;

    public CircularMessageBuffer(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public void add(ViewerMessage message) {
        if (firstMessageTime == null) {
            firstMessageTime = Instant.now();
        }
        totalReceived.incrementAndGet();
        buffer.addFirst(message);

        while (buffer.size() > maxCapacity) {
            buffer.pollLast();
        }
    }

    public ViewerMessage getById(String id) {
        return buffer.stream()
                .filter(m -> m.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public PagedResponse<ViewerMessage> query(int page, int size, String commandType,
                                               String keyword, boolean ascending) {
        Stream<ViewerMessage> stream = buffer.stream();

        if (commandType != null && !commandType.isEmpty()) {
            stream = stream.filter(m -> commandType.equalsIgnoreCase(m.getCommandType()));
        }
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            stream = stream.filter(m ->
                    (m.getJsonData() != null && m.getJsonData().toLowerCase().contains(lowerKeyword)) ||
                    (m.getCommandType() != null && m.getCommandType().toLowerCase().contains(lowerKeyword)) ||
                    (m.getSourceService() != null && m.getSourceService().toLowerCase().contains(lowerKeyword))
            );
        }

        List<ViewerMessage> filtered = stream.collect(Collectors.toList());

        if (ascending) {
            Collections.reverse(filtered);
        }

        long totalElements = filtered.size();
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, filtered.size());

        List<ViewerMessage> pageContent;
        if (fromIndex >= filtered.size()) {
            pageContent = Collections.emptyList();
        } else {
            pageContent = filtered.subList(fromIndex, toIndex);
        }

        return new PagedResponse<>(pageContent, page, size, totalElements);
    }

    public Set<String> getCommandTypes() {
        return buffer.stream()
                .map(ViewerMessage::getCommandType)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public BufferStats getStats() {
        long count = buffer.size();
        Instant oldest = null;
        Instant newest = null;

        Iterator<ViewerMessage> it = buffer.iterator();
        if (it.hasNext()) {
            ViewerMessage first = it.next();
            newest = first.getTimestamp();
        }
        Iterator<ViewerMessage> descIt = buffer.descendingIterator();
        if (descIt.hasNext()) {
            ViewerMessage last = descIt.next();
            oldest = last.getTimestamp();
        }

        double msgPerSec = 0;
        if (firstMessageTime != null) {
            long elapsedSeconds = Math.max(1, Instant.now().getEpochSecond() - firstMessageTime.getEpochSecond());
            msgPerSec = (double) totalReceived.get() / elapsedSeconds;
        }

        return new BufferStats(count, oldest, newest, msgPerSec);
    }

    public ServiceGraphData getServiceGraph() {
        Map<String, Long> nodeMessageCounts = new HashMap<>();
        Map<String, Map<String, Long>> edgeCounts = new HashMap<>();
        Map<String, Map<String, Map<String, Long>>> edgeCommandCounts = new HashMap<>();

        for (ViewerMessage msg : buffer) {
            String source = msg.getSourceService();
            String target = msg.getTargetService();
            if (source == null) continue;

            nodeMessageCounts.merge(source, 1L, Long::sum);
            if (target != null) {
                nodeMessageCounts.merge(target, 0L, Long::sum);
                edgeCounts.computeIfAbsent(source, k -> new HashMap<>())
                          .merge(target, 1L, Long::sum);
                edgeCommandCounts.computeIfAbsent(source, k -> new HashMap<>())
                                 .computeIfAbsent(target, k -> new HashMap<>())
                                 .merge(msg.getCommandType() != null ? msg.getCommandType() : "UNKNOWN", 1L, Long::sum);
            }
        }

        List<ServiceGraphData.ServiceNode> nodes = nodeMessageCounts.entrySet().stream()
                .map(e -> new ServiceGraphData.ServiceNode(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        List<ServiceGraphData.ServiceEdge> edges = new ArrayList<>();
        edgeCounts.forEach((source, targets) ->
                targets.forEach((target, count) -> {
                    String topCmd = edgeCommandCounts.getOrDefault(source, Map.of())
                            .getOrDefault(target, Map.of())
                            .entrySet().stream()
                            .max(Map.Entry.comparingByValue())
                            .map(Map.Entry::getKey)
                            .orElse("UNKNOWN");
                    edges.add(new ServiceGraphData.ServiceEdge(source, target, count, topCmd));
                })
        );

        return new ServiceGraphData(nodes, edges);
    }

    public List<String> getDistinctMessageIds(int limit) {
        return buffer.stream()
                .map(ViewerMessage::getMessageId)
                .filter(Objects::nonNull)
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<ViewerMessage> getMessageFlow(String messageId) {
        if (messageId == null) return Collections.emptyList();
        return buffer.stream()
                .filter(m -> messageId.equals(m.getMessageId()))
                .sorted(Comparator.comparing(ViewerMessage::getTimestamp))
                .collect(Collectors.toList());
    }

    public int size() {
        return buffer.size();
    }
}
