package com.messageviewer.backend.controller;

import com.messageviewer.backend.service.MessageQueryService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StatsScheduler {

    private final MessageQueryService queryService;
    private final SimpMessagingTemplate messagingTemplate;

    public StatsScheduler(MessageQueryService queryService, SimpMessagingTemplate messagingTemplate) {
        this.queryService = queryService;
        this.messagingTemplate = messagingTemplate;
    }

    @Scheduled(fixedRateString = "${messageviewer.stats.broadcast-interval-ms:2000}")
    public void broadcastStats() {
        messagingTemplate.convertAndSend("/topic/stats", queryService.getStats());
    }
}
