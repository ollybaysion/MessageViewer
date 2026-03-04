package com.messageviewer.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.messageviewer.backend.model.ReplayScenario;
import com.messageviewer.backend.model.ViewerMessage;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ReplayScenarioService {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final Map<String, ReplayScenario> scenarios = new LinkedHashMap<>();
    private final Random random = new Random(42); // fixed seed for reproducibility

    @PostConstruct
    public void init() {
        scenarios.put("scenario-order-flow", generateOrderFlowScenario());
        scenarios.put("scenario-user-registration", generateUserRegistrationScenario());
        scenarios.put("scenario-full-chain", generateFullChainScenario());
    }

    public List<ReplayScenario> listScenarios() {
        return new ArrayList<>(scenarios.values());
    }

    public ReplayScenario getScenario(String id) {
        return scenarios.get(id);
    }

    // ---- Scenario generators (produce full ViewerMessage objects) ----

    private ReplayScenario generateOrderFlowScenario() {
        List<ViewerMessage> messages = new ArrayList<>();
        Instant baseTime = Instant.now().minus(1, ChronoUnit.HOURS);

        String[] customers = {"Alice", "Bob", "Charlie", "Diana", "Eve"};
        String[] items = {"Laptop", "Phone", "Tablet", "Monitor", "Keyboard", "Mouse", "SSD", "RAM", "GPU", "CPU"};
        String[][] routes = {
                {"agent-alpha:order-service", "agent-beta:payment-service"},
                {"agent-beta:payment-service", "agent-gamma:inventory-service"},
                {"agent-gamma:inventory-service", "agent-gamma:warehouse-service"},
                {"agent-alpha:order-service", "agent-gamma:inventory-service"},
                {"agent-beta:payment-service", "agent-beta:billing-service"},
        };
        String[] cmdTypes = {"ORDER_CREATE", "ORDER_UPDATE", "PAYMENT_PROCESS", "INVENTORY_SYNC", "ORDER_CANCEL"};

        for (int i = 0; i < 120; i++) {
            String msgId = String.format("ord-%04d", i + 1);
            String customer = customers[i % customers.length];
            String item = items[i % items.length];
            double amount = 100 + (i * 37 % 900) + 0.99;
            long orderId = 10000 + i;
            String[] route = routes[i % routes.length];
            String cmd = cmdTypes[i % cmdTypes.length];
            Instant ts = baseTime.plusMillis(i * 500L);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("messageId", msgId);
            data.put("commandType", cmd);
            data.put("sourceService", route[0]);
            data.put("targetService", route[1]);
            data.put("timestamp", ts.toString());
            data.put("orderId", orderId);
            data.put("customerName", customer);
            data.put("amount", amount);
            data.put("itemDescription", item);
            data.put("quantity", 1 + (i % 5));
            data.put("priority", i % 3 == 0 ? "HIGH" : (i % 3 == 1 ? "MEDIUM" : "LOW"));

            messages.add(toViewerMessage(UUID.randomUUID().toString(), msgId, ts, cmd, route[0], route[1], data));
        }

        return new ReplayScenario("scenario-order-flow", "Order Processing Flow",
                "120 order messages across agents: order creation, payment, inventory sync.", messages);
    }

    private ReplayScenario generateUserRegistrationScenario() {
        List<ViewerMessage> messages = new ArrayList<>();
        Instant baseTime = Instant.now().minus(2, ChronoUnit.HOURS);

        String[] usernames = {"alice", "bob", "charlie", "diana", "eve", "frank", "grace", "henry", "iris", "jack"};
        String[] emails = {"alice@corp.com", "bob@corp.com", "charlie@corp.com", "diana@corp.com", "eve@corp.com",
                "frank@corp.com", "grace@corp.com", "henry@corp.com", "iris@corp.com", "jack@corp.com"};
        String[] actions = {"register", "validate_email", "create_profile", "assign_role", "send_welcome", "sync_ldap"};
        String[][] routes = {
                {"agent-alpha:order-service", "agent-beta:payment-service"},
                {"agent-beta:payment-service", "agent-gamma:inventory-service"},
                {"agent-alpha:order-service", "agent-gamma:inventory-service"},
        };
        String[] cmdTypes = {"USER_REGISTER", "USER_UPDATE", "NOTIFICATION_SEND"};

        for (int i = 0; i < 100; i++) {
            String msgId = String.format("usr-%04d", i + 1);
            String username = usernames[i % usernames.length];
            String email = emails[i % emails.length];
            String action = actions[i % actions.length];
            long userId = 5000 + i;
            String[] route = routes[i % routes.length];
            String cmd = cmdTypes[i % cmdTypes.length];
            Instant ts = baseTime.plusMillis(i * 600L);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("messageId", msgId);
            data.put("commandType", cmd);
            data.put("sourceService", route[0]);
            data.put("targetService", route[1]);
            data.put("timestamp", ts.toString());
            data.put("userId", userId);
            data.put("username", username);
            data.put("email", email);
            data.put("action", action);
            data.put("department", i % 4 == 0 ? "engineering" : (i % 4 == 1 ? "sales" : (i % 4 == 2 ? "marketing" : "support")));

            messages.add(toViewerMessage(UUID.randomUUID().toString(), msgId, ts, cmd, route[0], route[1], data));
        }

        return new ReplayScenario("scenario-user-registration", "User Registration Flow",
                "100 user registration messages: registration, validation, notifications.", messages);
    }

    private ReplayScenario generateFullChainScenario() {
        List<ViewerMessage> messages = new ArrayList<>();
        Instant baseTime = Instant.now().minus(30, ChronoUnit.MINUTES);

        // This scenario simulates messages flowing: internal(heap) -> cross-agent(kafka) -> internal(heap)
        String[][] hops = {
                {"agent-alpha:validation-service", "agent-alpha:order-service"},       // heap
                {"agent-alpha:order-service", "agent-beta:payment-service"},            // kafka
                {"agent-beta:payment-service", "agent-beta:billing-service"},           // heap
                {"agent-beta:billing-service", "agent-beta:ledger-service"},            // heap
                {"agent-beta:payment-service", "agent-gamma:inventory-service"},        // kafka
                {"agent-gamma:inventory-service", "agent-gamma:warehouse-service"},     // heap
                {"agent-gamma:warehouse-service", "agent-gamma:shipping-service"},      // heap
                {"agent-gamma:inventory-service", "agent-alpha:order-service"},         // kafka
                {"agent-alpha:order-service", "agent-alpha:routing-service"},           // heap
                {"agent-alpha:routing-service", "agent-alpha:validation-service"},      // heap
        };
        String[] cmdTypes = {"ORDER_CREATE", "PAYMENT_PROCESS", "INVENTORY_SYNC", "ORDER_UPDATE", "NOTIFICATION_SEND"};
        String[] customers = {"Diana", "Eve", "Frank", "Grace", "Henry"};
        String[] items = {"Monitor", "Keyboard", "Headset", "Webcam", "Dock"};

        for (int i = 0; i < 150; i++) {
            String msgId = String.format("chain-%04d", i + 1);
            String[] hop = hops[i % hops.length];
            String cmd = cmdTypes[i % cmdTypes.length];
            String customer = customers[i % customers.length];
            String item = items[i % items.length];
            double amount = 200 + (i * 23 % 800) + 0.50;
            long orderId = 20000 + i;
            Instant ts = baseTime.plusMillis(i * 400L);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("messageId", msgId);
            data.put("commandType", cmd);
            data.put("sourceService", hop[0]);
            data.put("targetService", hop[1]);
            data.put("timestamp", ts.toString());
            data.put("orderId", orderId);
            data.put("customerName", customer);
            data.put("amount", amount);
            data.put("itemDescription", item);
            data.put("step", (i % hops.length) + 1);
            data.put("totalSteps", hops.length);

            messages.add(toViewerMessage(UUID.randomUUID().toString(), msgId, ts, cmd, hop[0], hop[1], data));
        }

        return new ReplayScenario("scenario-full-chain", "Full Cross-Agent Chain",
                "150 messages across all agents: internal heap + cross-agent Kafka hops.", messages);
    }

    private ViewerMessage toViewerMessage(String id, String messageId, Instant timestamp,
                                           String commandType, String source, String target,
                                           Map<String, Object> data) {
        String jsonData;
        try {
            jsonData = MAPPER.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            jsonData = "{}";
        }
        String summary = jsonData.length() > 200 ? jsonData.substring(0, 200) + "..." : jsonData;
        return new ViewerMessage(id, messageId, timestamp, commandType, source, target, summary, jsonData);
    }
}
