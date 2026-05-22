package com.taskengine;

import java.util.concurrent.atomic.AtomicInteger;

public class TaskMetrics {
    private final AtomicInteger submitted = new AtomicInteger();
    private final AtomicInteger completed = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();
    private final AtomicInteger retried = new AtomicInteger();

    public void incrementSubmitted() { submitted.incrementAndGet(); }
    public void incrementCompleted() { completed.incrementAndGet(); }
    public void incrementFailed() { failed.incrementAndGet(); }
    public void incrementRetried() { retried.incrementAndGet(); }

    public int getSubmitted() { return submitted.get(); }
    public int getCompleted() { return completed.get(); }
    public int getFailed() { return failed.get(); }
    public int getRetried() { return retried.get(); }

    @Override
    public String toString() {
        return String.format("Metrics[submitted=%d, completed=%d, failed=%d, retried=%d]",
                submitted.get(), completed.get(), failed.get(), retried.get());
    }
}