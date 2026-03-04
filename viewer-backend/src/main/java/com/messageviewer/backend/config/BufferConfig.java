package com.messageviewer.backend.config;

import com.messageviewer.backend.buffer.CircularMessageBuffer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BufferConfig {

    @Value("${messageviewer.buffer.max-capacity:100000}")
    private int maxCapacity;

    @Bean
    public CircularMessageBuffer circularMessageBuffer() {
        return new CircularMessageBuffer(maxCapacity);
    }
}
