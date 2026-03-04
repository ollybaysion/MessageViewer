package com.messageviewer.backend.model;

import java.time.Instant;

public class BufferStats {

    private long totalCount;
    private Instant oldestTimestamp;
    private Instant newestTimestamp;
    private double messagesPerSecond;

    public BufferStats(long totalCount, Instant oldestTimestamp, Instant newestTimestamp, double messagesPerSecond) {
        this.totalCount = totalCount;
        this.oldestTimestamp = oldestTimestamp;
        this.newestTimestamp = newestTimestamp;
        this.messagesPerSecond = messagesPerSecond;
    }

    public long getTotalCount() { return totalCount; }
    public Instant getOldestTimestamp() { return oldestTimestamp; }
    public Instant getNewestTimestamp() { return newestTimestamp; }
    public double getMessagesPerSecond() { return messagesPerSecond; }
}
