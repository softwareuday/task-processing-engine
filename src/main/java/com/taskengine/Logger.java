package com.taskengine;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private final BufferedWriter writer;
    private final Object lock = new Object();
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Logger(String filePath) {
        try {
            writer = new BufferedWriter(new FileWriter(filePath, true));
        } catch (IOException e) {
            throw new RuntimeException("Cannot open log file", e);
        }
    }

    public void log(String message) {
        synchronized (lock) {
            try {
                String ts = LocalDateTime.now().format(DT);
                writer.write("[" + ts + "] " + message);
                writer.newLine();
                writer.flush();
            } catch (IOException e) {
                System.err.println("Log error: " + e.getMessage());
            }
        }
    }

    public void close() {
        synchronized (lock) {
            try { writer.close(); } catch (IOException e) { /* ignore */ }
        }
    }
}