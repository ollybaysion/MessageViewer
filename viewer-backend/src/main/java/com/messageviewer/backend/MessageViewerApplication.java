package com.messageviewer.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MessageViewerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessageViewerApplication.class, args);
    }
}
