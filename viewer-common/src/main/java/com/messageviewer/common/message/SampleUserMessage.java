package com.messageviewer.common.message;

import com.messageviewer.common.command.CommandType;

public class SampleUserMessage extends BaseMessage {

    private long userId;
    private String username;
    private String email;
    private String action;

    public SampleUserMessage() {
    }

    public SampleUserMessage(CommandType commandType, String sourceService, String targetService,
                              long userId, String username, String email, String action) {
        super(commandType, sourceService, targetService);
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.action = action;
    }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
}
