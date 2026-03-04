package com.messageviewer.backend.source;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.Consumer;

@Component
@ConditionalOnProperty(name = "messageviewer.source.file.enabled", havingValue = "true", matchIfMissing = false)
public class KafkaFileMessageSource implements MessageSource {

    private static final Logger log = LoggerFactory.getLogger(KafkaFileMessageSource.class);

    @Value("${messageviewer.source.file.directory:./data}")
    private String fileDirectory;

    @Value("${messageviewer.source.file.pattern:*.dat}")
    private String filePattern;

    private volatile boolean running;

    @Override
    public void start(Consumer<byte[]> onMessage) {
        running = true;
        Thread loaderThread = new Thread(() -> loadFiles(onMessage), "file-source");
        loaderThread.setDaemon(true);
        loaderThread.start();
        log.info("KafkaFileMessageSource started, reading from: {}", fileDirectory);
    }

    private void loadFiles(Consumer<byte[]> onMessage) {
        Path dir = Paths.get(fileDirectory);
        if (!Files.exists(dir)) {
            log.warn("File directory does not exist: {}", fileDirectory);
            return;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, filePattern)) {
            for (Path file : stream) {
                if (!running) break;
                log.info("Loading messages from file: {}", file);
                loadSingleFile(file, onMessage);
            }
        } catch (IOException e) {
            log.error("Error reading file directory: {}", fileDirectory, e);
        }
    }

    private void loadSingleFile(Path file, Consumer<byte[]> onMessage) {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(file.toFile()))) {
            while (running && dis.available() > 0) {
                int length = dis.readInt();
                if (length <= 0 || length > 10_000_000) {
                    log.warn("Invalid message length {} in file {}, skipping rest", length, file);
                    break;
                }
                byte[] data = new byte[length];
                dis.readFully(data);
                onMessage.accept(data);
            }
        } catch (IOException e) {
            log.error("Error reading file: {}", file, e);
        }
    }

    @Override
    public void stop() {
        running = false;
        log.info("KafkaFileMessageSource stopped");
    }

    @Override
    public String getSourceType() {
        return "kafkafile";
    }
}
