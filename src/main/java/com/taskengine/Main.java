package com.taskengine;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final String LOG_FILE = "task_engine.log";

    public static void main(String[] args) throws InterruptedException {
        Logger logger = new Logger(LOG_FILE);
        RetryPolicy retryPolicy = new RetryPolicy(3, 1000, true); // max 3 retries, exponential backoff
        TaskProcessor processor = new TaskProcessor(10, 4, retryPolicy, logger);

        // Start the workers
        processor.start();

        // Submit some immediate tasks
        for (int i = 1; i <= 10; i++) {
            CompletableFuture<TaskResult> future = processor.submitTask("TaskPayload-" + i);
            future.thenAccept(result -> System.out.println("Result received: " + result));
        }

        // Submit a delayed task (executes after 3 seconds)
        CompletableFuture<TaskResult> delayedFuture = processor.submitDelayedTask("DelayedTask", 3000);
        delayedFuture.thenAccept(result -> System.out.println("Delayed result: " + result));

        // Let the engine run for a few seconds
        Thread.sleep(10000);

        // Shutdown gracefully
        processor.shutdown();

        // Wait for termination
        TimeUnit.SECONDS.sleep(2);

        System.out.println("Final metrics: " + processor.getMetrics());
        logger.close();
    }
}