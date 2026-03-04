package com.messageviewer.backend.controller;

import com.messageviewer.backend.model.*;
import com.messageviewer.backend.service.MessageQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/messages")
public class MessageRestController {

    private final MessageQueryService queryService;

    public MessageRestController(MessageQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public PagedResponse<ViewerMessage> getMessages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String commandType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "DESC") String order) {
        return queryService.getMessages(page, size, commandType, keyword, order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ViewerMessage> getMessageById(@PathVariable String id) {
        ViewerMessage message = queryService.getMessageById(id);
        if (message == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(message);
    }

    @GetMapping("/command-types")
    public Set<String> getCommandTypes() {
        return queryService.getCommandTypes();
    }

    @GetMapping("/stats")
    public BufferStats getStats() {
        return queryService.getStats();
    }

    @GetMapping("/service-graph")
    public ServiceGraphData getServiceGraph() {
        return queryService.getServiceGraph();
    }

    @GetMapping("/message-ids")
    public List<String> getMessageIds(@RequestParam(defaultValue = "100") int limit) {
        return queryService.getMessageIds(limit);
    }

    @GetMapping("/flow/{messageId}")
    public MessageFlowData getMessageFlow(@PathVariable String messageId) {
        return queryService.getMessageFlow(messageId);
    }
}
