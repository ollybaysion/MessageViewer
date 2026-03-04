package com.messageviewer.backend.model;

import java.util.List;

public class ReplayScenario {

    private String id;
    private String name;
    private String description;
    private List<ViewerMessage> inputMessages;

    public ReplayScenario() {
    }

    public ReplayScenario(String id, String name, String description, List<ViewerMessage> inputMessages) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.inputMessages = inputMessages;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<ViewerMessage> getInputMessages() { return inputMessages; }
    public void setInputMessages(List<ViewerMessage> inputMessages) { this.inputMessages = inputMessages; }
}
