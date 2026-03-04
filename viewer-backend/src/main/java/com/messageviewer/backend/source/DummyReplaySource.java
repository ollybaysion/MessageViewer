package com.messageviewer.backend.source;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.messageviewer.backend.buffer.CircularMessageBuffer;
import com.messageviewer.backend.model.ReplayScenario;
import com.messageviewer.backend.model.ViewerMessage;
import com.messageviewer.backend.service.ReplayScenarioService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;

/**
 * Generates simulated intra-agent processing messages from replay scenario inputs.
 * <p>
 * When a replay input message arrives at a target service (e.g. agent-beta:payment-service),
 * this source simulates the internal processing chain within that agent
 * (e.g. payment-service → billing-service → ledger-service).
 * <p>
 * The generated messages share the same messageId as the input, so they appear
 * in the Message Flow view as part of the same chain.
 */
@Component
public class DummyReplaySource {

    private static final Logger log = LoggerFactory.getLogger(DummyReplaySource.class);

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    // Agent -> Service hierarchy (must match ReplayScenarioService routes)
    private static final Map<String, String[]> AGENT_SERVICES = new LinkedHashMap<>();
    static {
        AGENT_SERVICES.put("agent-alpha", new String[]{"order-service", "validation-service", "routing-service"});
        AGENT_SERVICES.put("agent-beta", new String[]{"payment-service", "billing-service", "ledger-service"});
        AGENT_SERVICES.put("agent-gamma", new String[]{"inventory-service", "warehouse-service", "shipping-service"});
    }

    private static final String[] DERIVED_COMMANDS = {
            "VALIDATE", "TRANSFORM", "ENRICH", "ROUTE", "PERSIST", "ACKNOWLEDGE"
    };

    private final ReplayScenarioService scenarioService;
    private final CircularMessageBuffer messageBuffer;
    private final Random random = new Random(123); // fixed seed for reproducibility

    public DummyReplaySource(ReplayScenarioService scenarioService, CircularMessageBuffer messageBuffer) {
        this.scenarioService = scenarioService;
        this.messageBuffer = messageBuffer;
    }

    @PostConstruct
    public void init() {
        List<ReplayScenario> scenarios = scenarioService.listScenarios();
        int inputCount = 0;
        int derivedCount = 0;

        for (ReplayScenario scenario : scenarios) {
            for (ViewerMessage inputMsg : scenario.getInputMessages()) {
                // Add the original input message to the buffer
                messageBuffer.add(inputMsg);
                inputCount++;

                // Generate simulated intra-agent processing messages
                List<ViewerMessage> derived = generateDerivedMessages(inputMsg);
                for (ViewerMessage d : derived) {
                    messageBuffer.add(d);
                    derivedCount++;
                }
            }
        }

        log.info("DummyReplaySource: added {} input messages + {} simulated processing messages to buffer",
                inputCount, derivedCount);
    }

    /**
     * For a given input message, simulate intra-agent processing at the target agent.
     * The target service receives the message and forwards it through 1-2 other services
     * within the same agent (via heap).
     */
    private List<ViewerMessage> generateDerivedMessages(ViewerMessage input) {
        String targetService = input.getTargetService();
        if (targetService == null) return Collections.emptyList();

        String[] parts = targetService.split(":");
        if (parts.length != 2) return Collections.emptyList();

        String agentName = parts[0];
        String serviceName = parts[1];
        String[] services = AGENT_SERVICES.get(agentName);
        if (services == null) return Collections.emptyList();

        // Find other services in the same agent (excluding the target service itself)
        List<String> otherServices = new ArrayList<>();
        for (String s : services) {
            if (!s.equals(serviceName)) {
                otherServices.add(s);
            }
        }
        if (otherServices.isEmpty()) return Collections.emptyList();

        // Generate 1-2 intra-agent hops
        int hops = 1 + random.nextInt(Math.min(2, otherServices.size()));
        Collections.shuffle(otherServices, random);

        List<ViewerMessage> derived = new ArrayList<>();
        String currentSource = targetService;
        Instant ts = input.getTimestamp().plusMillis(10 + random.nextInt(50));

        for (int i = 0; i < hops; i++) {
            String nextTarget = agentName + ":" + otherServices.get(i);
            String cmd = DERIVED_COMMANDS[random.nextInt(DERIVED_COMMANDS.length)];

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("messageId", input.getMessageId());
            data.put("commandType", cmd);
            data.put("sourceService", currentSource);
            data.put("targetService", nextTarget);
            data.put("timestamp", ts.toString());
            data.put("derivedFrom", input.getId());
            data.put("processingStep", i + 1);
            data.put("transport", "heap");

            // Copy some fields from the original input data
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> inputData = MAPPER.readValue(input.getJsonData(), Map.class);
                if (inputData.containsKey("orderId")) data.put("orderId", inputData.get("orderId"));
                if (inputData.containsKey("customerName")) data.put("customerName", inputData.get("customerName"));
                if (inputData.containsKey("amount")) data.put("amount", inputData.get("amount"));
                if (inputData.containsKey("userId")) data.put("userId", inputData.get("userId"));
                if (inputData.containsKey("username")) data.put("username", inputData.get("username"));
            } catch (JsonProcessingException ignored) {
            }

            String jsonData;
            try {
                jsonData = MAPPER.writeValueAsString(data);
            } catch (JsonProcessingException e) {
                jsonData = "{}";
            }
            String summary = jsonData.length() > 200 ? jsonData.substring(0, 200) + "..." : jsonData;

            derived.add(new ViewerMessage(
                    UUID.randomUUID().toString(),
                    input.getMessageId(),
                    ts,
                    cmd,
                    currentSource,
                    nextTarget,
                    summary,
                    jsonData
            ));

            currentSource = nextTarget;
            ts = ts.plusMillis(5 + random.nextInt(30));
        }

        return derived;
    }
}
