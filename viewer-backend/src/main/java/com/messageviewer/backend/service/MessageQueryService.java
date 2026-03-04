package com.messageviewer.backend.service;

import com.messageviewer.backend.buffer.CircularMessageBuffer;
import com.messageviewer.backend.model.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class MessageQueryService {

    private final CircularMessageBuffer messageBuffer;

    public MessageQueryService(CircularMessageBuffer messageBuffer) {
        this.messageBuffer = messageBuffer;
    }

    public PagedResponse<ViewerMessage> getMessages(int page, int size, String commandType,
                                                     String keyword, String order) {
        boolean ascending = "ASC".equalsIgnoreCase(order);
        return messageBuffer.query(page, size, commandType, keyword, ascending);
    }

    public ViewerMessage getMessageById(String id) {
        return messageBuffer.getById(id);
    }

    public Set<String> getCommandTypes() {
        return messageBuffer.getCommandTypes();
    }

    public BufferStats getStats() {
        return messageBuffer.getStats();
    }

    public ServiceGraphData getServiceGraph() {
        return messageBuffer.getServiceGraph();
    }

    public List<String> getMessageIds(int limit) {
        return messageBuffer.getDistinctMessageIds(limit);
    }

    public MessageFlowData getMessageFlow(String messageId) {
        List<ViewerMessage> steps = messageBuffer.getMessageFlow(messageId);
        return new MessageFlowData(messageId, steps);
    }
}
