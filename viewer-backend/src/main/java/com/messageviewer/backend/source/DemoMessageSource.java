package com.messageviewer.backend.source;

import com.messageviewer.common.message.BaseMessage;
import com.messageviewer.common.serde.KryoCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Component
@ConditionalOnProperty(name = "messageviewer.source.demo.enabled", havingValue = "true", matchIfMissing = true)
public class DemoMessageSource implements MessageSource {

    private static final Logger log = LoggerFactory.getLogger(DemoMessageSource.class);

    private final KryoCodec kryoCodec = new KryoCodec();
    private ScheduledExecutorService scheduler;

    @Override
    public void start(Consumer<byte[]> onMessage) {
        log.info("Starting DemoMessageSource (no random messages, replay-only)");
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "demo-source");
            t.setDaemon(true);
            return t;
        });

        // No random message generation — replay scenarios are served via REST API
        log.info("DemoMessageSource started. Replay scenarios available via /api/replay/scenarios");
    }

    @Override
    public void stop() {
        if (scheduler != null) {
            scheduler.shutdown();
            log.info("DemoMessageSource stopped");
        }
    }

    @Override
    public String getSourceType() {
        return "demo";
    }
}
