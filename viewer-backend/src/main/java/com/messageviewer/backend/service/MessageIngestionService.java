package com.messageviewer.backend.service;

import com.messageviewer.backend.buffer.CircularMessageBuffer;
import com.messageviewer.backend.model.ViewerMessage;
import com.messageviewer.backend.source.MessageSource;
import com.messageviewer.backend.util.JsonConverter;
import com.messageviewer.backend.util.RateLimiter;
import com.messageviewer.common.message.BaseMessage;
import com.messageviewer.common.serde.KryoCodec;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageIngestionService {

    private static final Logger log = LoggerFactory.getLogger(MessageIngestionService.class);

    private final List<MessageSource> messageSources;
    private final CircularMessageBuffer messageBuffer;
    private final SimpMessagingTemplate messagingTemplate;
    private final KryoCodec kryoCodec = new KryoCodec();
    private final JsonConverter jsonConverter = new JsonConverter();
    private final RateLimiter rateLimiter;

    @Value("${messageviewer.ratelimit.flush-interval-ms:200}")
    private long flushIntervalMs;

    @Value("${messageviewer.ratelimit.max-batch-size:50}")
    private int maxBatchSize;

    public MessageIngestionService(List<MessageSource> messageSources,
                                    CircularMessageBuffer messageBuffer,
                                    SimpMessagingTemplate messagingTemplate) {
        this.messageSources = messageSources;
        this.messageBuffer = messageBuffer;
        this.messagingTemplate = messagingTemplate;
        this.rateLimiter = new RateLimiter(200, 50);
    }

    @PostConstruct
    public void init() {
        rateLimiter.start(flushIntervalMs, this::broadcastBatch);

        for (MessageSource source : messageSources) {
            log.info("Starting message source: {} ({})", source.getSourceType(), source.getClass().getSimpleName());
            source.start(this::onRawMessage);
        }
    }

    private void onRawMessage(byte[] data) {
        try {
            Object deserialized = kryoCodec.deserialize(data);
            ViewerMessage viewerMessage;

            if (deserialized instanceof BaseMessage baseMessage) {
                viewerMessage = jsonConverter.convert(baseMessage);
            } else {
                viewerMessage = jsonConverter.convertRaw(deserialized, "UNKNOWN", "unknown");
            }

            messageBuffer.add(viewerMessage);
            rateLimiter.submit(viewerMessage);
        } catch (Exception e) {
            log.error("Error processing message", e);
        }
    }

    private void broadcastBatch(List<ViewerMessage> batch) {
        try {
            messagingTemplate.convertAndSend("/topic/messages", batch);
        } catch (Exception e) {
            log.error("Error broadcasting messages", e);
        }
    }

    @PreDestroy
    public void shutdown() {
        for (MessageSource source : messageSources) {
            source.stop();
        }
        rateLimiter.shutdown();
    }
}
