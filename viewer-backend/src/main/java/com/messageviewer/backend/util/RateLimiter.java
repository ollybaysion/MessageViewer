package com.messageviewer.backend.util;

import com.messageviewer.backend.model.ViewerMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class RateLimiter {

    private final ConcurrentLinkedQueue<ViewerMessage> pendingMessages = new ConcurrentLinkedQueue<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "rate-limiter");
        t.setDaemon(true);
        return t;
    });
    private final int maxBatchSize;

    public RateLimiter(long flushIntervalMs, int maxBatchSize) {
        this.maxBatchSize = maxBatchSize;
    }

    public void start(long flushIntervalMs, Consumer<List<ViewerMessage>> batchConsumer) {
        scheduler.scheduleAtFixedRate(() -> {
            List<ViewerMessage> batch = new ArrayList<>(maxBatchSize);
            ViewerMessage msg;
            while (batch.size() < maxBatchSize && (msg = pendingMessages.poll()) != null) {
                batch.add(msg);
            }
            if (!batch.isEmpty()) {
                batchConsumer.accept(batch);
            }
        }, flushIntervalMs, flushIntervalMs, TimeUnit.MILLISECONDS);
    }

    public void submit(ViewerMessage message) {
        pendingMessages.offer(message);
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
