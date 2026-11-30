package com.campusconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
@EnableAsync
public class CampusConnectApplication {

    public static void main(String[] args) {
        ensureDataDirectoryExists();
        SpringApplication.run(CampusConnectApplication.class, args);
    }

    private static void ensureDataDirectoryExists() {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to create SQLite data directory", ex);
        }
    }
}
