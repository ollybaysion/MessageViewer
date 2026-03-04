package com.messageviewer.backend.source;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
@ConditionalOnProperty(name = "messageviewer.source.kafka.enabled", havingValue = "true", matchIfMissing = false)
public class KafkaMessageSource implements MessageSource {

    private static final Logger log = LoggerFactory.getLogger(KafkaMessageSource.class);

    private Consumer<byte[]> onMessage;

    @Override
    public void start(Consumer<byte[]> onMessage) {
        this.onMessage = onMessage;
        log.info("KafkaMessageSource started - waiting for messages from Kafka listener");
    }

    @KafkaListener(
            topics = "${messageviewer.source.kafka.topics:messages}",
            groupId = "${messageviewer.source.kafka.group-id:message-viewer}"
    )
    public void onKafkaMessage(byte[] data) {
        if (onMessage != null) {
            onMessage.accept(data);
        }
    }

    @Override
    public void stop() {
        this.onMessage = null;
        log.info("KafkaMessageSource stopped");
    }

    @Override
    public String getSourceType() {
        return "kafka";
    }
}
