package com.taskengine;

public class RetryPolicy {
    private final int maxRetries;
    private final long delayMs;
    private final boolean exponentialBackoff;

    public RetryPolicy(int maxRetries, long delayMs, boolean exponentialBackoff) {
        this.maxRetries = maxRetries;
        this.delayMs = delayMs;
        this.exponentialBackoff = exponentialBackoff;
    }

    public boolean shouldRetry(int currentRetryCount) {
        return currentRetryCount < maxRetries;
    }

    public long getDelay(int currentRetryCount) {
        if (exponentialBackoff) {
            return delayMs * (long) Math.pow(2, currentRetryCount - 1);
        }
        return delayMs;
    }
}
