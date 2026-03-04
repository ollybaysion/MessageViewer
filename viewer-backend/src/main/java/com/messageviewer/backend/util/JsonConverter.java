package com.messageviewer.backend.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.messageviewer.common.message.BaseMessage;
import com.messageviewer.backend.model.ViewerMessage;

import java.util.UUID;

public class JsonConverter {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private static final int SUMMARY_MAX_LENGTH = 200;

    public ViewerMessage convert(BaseMessage message) {
        String jsonData;
        try {
            jsonData = OBJECT_MAPPER.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            jsonData = "{\"error\": \"Failed to serialize: " + e.getMessage() + "\"}";
        }

        String summary = jsonData.length() > SUMMARY_MAX_LENGTH
                ? jsonData.substring(0, SUMMARY_MAX_LENGTH) + "..."
                : jsonData;

        return new ViewerMessage(
                UUID.randomUUID().toString(),
                message.getMessageId(),
                message.getTimestamp(),
                message.getCommandType() != null ? message.getCommandType().name() : "UNKNOWN",
                message.getSourceService(),
                message.getTargetService(),
                summary,
                jsonData
        );
    }

    public ViewerMessage convertRaw(Object obj, String commandType, String sourceService) {
        String jsonData;
        try {
            jsonData = OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            jsonData = "{\"error\": \"Failed to serialize: " + e.getMessage() + "\"}";
        }

        String summary = jsonData.length() > SUMMARY_MAX_LENGTH
                ? jsonData.substring(0, SUMMARY_MAX_LENGTH) + "..."
                : jsonData;

        return new ViewerMessage(
                UUID.randomUUID().toString(),
                null,
                java.time.Instant.now(),
                commandType != null ? commandType : "UNKNOWN",
                sourceService,
                null,
                summary,
                jsonData
        );
    }
}
