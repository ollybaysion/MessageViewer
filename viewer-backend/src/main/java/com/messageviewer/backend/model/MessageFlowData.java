package com.messageviewer.backend.model;

import java.util.List;

public class MessageFlowData {

    private String messageId;
    private List<ViewerMessage> steps;

    public MessageFlowData() {
    }

    public MessageFlowData(String messageId, List<ViewerMessage> steps) {
        this.messageId = messageId;
        this.steps = steps;
    }

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }
    public List<ViewerMessage> getSteps() { return steps; }
    public void setSteps(List<ViewerMessage> steps) { this.steps = steps; }
}
