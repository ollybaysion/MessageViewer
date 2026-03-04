package com.messageviewer.backend.source;

import java.util.function.Consumer;

public interface MessageSource {

    void start(Consumer<byte[]> onMessage);

    void stop();

    String getSourceType();
}
