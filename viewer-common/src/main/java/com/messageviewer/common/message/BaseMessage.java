package com.messageviewer.common.message;

import com.messageviewer.common.command.CommandType;
import java.io.Serializable;
import java.time.Instant;

public abstract class BaseMessage implements Serializable {

    private String messageId;
    private CommandType commandType;
    private String sourceService;
    private String targetService;
    private Instant timestamp;

    protected BaseMessage() {
    }

    protected BaseMessage(CommandType commandType, String sourceService, String targetService) {
        this.commandType = commandType;
        this.sourceService = sourceService;
        this.targetService = targetService;
        this.timestamp = Instant.now();
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public CommandType getCommandType() {
        return commandType;
    }

    public void setCommandType(CommandType commandType) {
        this.commandType = commandType;
    }

    public String getSourceService() {
        return sourceService;
    }

    public void setSourceService(String sourceService) {
        this.sourceService = sourceService;
    }

    public String getTargetService() {
        return targetService;
    }

    public void setTargetService(String targetService) {
        this.targetService = targetService;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
