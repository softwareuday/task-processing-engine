package com.taskengine;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

public class Task {
    private static int idCounter = 0;
    private final int id;
    private final String payload;
    private final LocalDateTime createdAt;
    private int retryCount;
    private TaskStatus status;
    private final CompletableFuture<TaskResult> future = new CompletableFuture<>();

    public Task(String payload) {
        this.id = ++idCounter;
        this.payload = payload;
        this.createdAt = LocalDateTime.now();
        this.retryCount = 0;
        this.status = TaskStatus.SUBMITTED;
    }

    // Getters and setters
    public int getId() { return id; }
    public String getPayload() { return payload; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public int getRetryCount() { return retryCount; }
    public void incrementRetry() { retryCount++; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public CompletableFuture<TaskResult> getFuture() { return future; }

    @Override
    public String toString() {
        return String.format("Task{id=%d, payload='%s', retries=%d, status=%s}", 
                id, payload, retryCount, status);
    }
}