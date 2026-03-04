package com.messageviewer.backend.controller;

import com.messageviewer.backend.model.ReplayScenario;
import com.messageviewer.backend.service.ReplayScenarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/replay")
public class ReplayController {

    private final ReplayScenarioService scenarioService;

    public ReplayController(ReplayScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    @GetMapping("/scenarios")
    public List<ReplayScenario> listScenarios() {
        return scenarioService.listScenarios();
    }

    @GetMapping("/scenarios/{id}")
    public ResponseEntity<ReplayScenario> getScenario(@PathVariable String id) {
        ReplayScenario scenario = scenarioService.getScenario(id);
        if (scenario == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(scenario);
    }

    @GetMapping("/message-ids")
    public List<String> getMessageIds() {
        Set<String> ids = new LinkedHashSet<>();
        for (ReplayScenario s : scenarioService.listScenarios()) {
            s.getInputMessages().forEach(m -> {
                if (m.getMessageId() != null) ids.add(m.getMessageId());
            });
        }
        return List.copyOf(ids);
    }
}
