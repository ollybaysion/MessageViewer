package com.messageviewer.backend.model;

import java.time.Instant;

public class ViewerMessage {

    private String id;
    private String messageId;
    private Instant timestamp;
    private String commandType;
    private String sourceService;
    private String targetService;
    private String summary;
    private String jsonData;

    public ViewerMessage() {
    }

    public ViewerMessage(String id, String messageId, Instant timestamp, String commandType,
                          String sourceService, String targetService, String summary, String jsonData) {
        this.id = id;
        this.messageId = messageId;
        this.timestamp = timestamp;
        this.commandType = commandType;
        this.sourceService = sourceService;
        this.targetService = targetService;
        this.summary = summary;
        this.jsonData = jsonData;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public String getCommandType() { return commandType; }
    public void setCommandType(String commandType) { this.commandType = commandType; }
    public String getSourceService() { return sourceService; }
    public void setSourceService(String sourceService) { this.sourceService = sourceService; }
    public String getTargetService() { return targetService; }
    public void setTargetService(String targetService) { this.targetService = targetService; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getJsonData() { return jsonData; }
    public void setJsonData(String jsonData) { this.jsonData = jsonData; }
}
