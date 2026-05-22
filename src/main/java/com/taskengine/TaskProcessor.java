package com.taskengine;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class TaskProcessor {
    private final TaskQueue taskQueue;
    private final ExecutorService workerPool;
    private final ScheduledExecutorService scheduler;
    private final RetryPolicy retryPolicy;
    private final TaskMetrics metrics;
    private final Logger logger;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final int workerCount;

    public TaskProcessor(int queueCapacity, int workerCount, RetryPolicy retryPolicy, Logger logger) {
        this.taskQueue = new TaskQueue(queueCapacity);
        this.workerCount = workerCount;
        this.workerPool = Executors.newFixedThreadPool(workerCount);
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.retryPolicy = retryPolicy;
        this.metrics = new TaskMetrics();
        this.logger = logger;
    }

    /**
     * Submit a task for immediate processing.
     * Returns a CompletableFuture that completes when the task finishes (success or final failure).
     */
    public CompletableFuture<TaskResult> submitTask(String payload) {
        Task task = new Task(payload);
        task.setStatus(TaskStatus.SUBMITTED);
        metrics.incrementSubmitted();
        logger.log("Task submitted: " + task);
        try {
            taskQueue.submit(task);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            task.getFuture().completeExceptionally(e);
            return task.getFuture();
        }
        return task.getFuture();
    }

    /**
     * Submit a task with a delay (in milliseconds).
     */
    public CompletableFuture<TaskResult> submitDelayedTask(String payload, long delayMs) {
        Task task = new Task(payload);
        task.setStatus(TaskStatus.SUBMITTED);
        metrics.incrementSubmitted();
        logger.log("Delayed task submitted (delay=" + delayMs + "ms): " + task);
        scheduler.schedule(() -> {
            try {
                taskQueue.submit(task);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                task.getFuture().completeExceptionally(e);
            }
        }, delayMs, TimeUnit.MILLISECONDS);
        return task.getFuture();
    }

    /**
     * Start the worker threads that continuously take tasks from the queue and process them.
     */
    public void start() {
        for (int i = 0; i < workerCount; i++) {
            workerPool.submit(new Worker());
        }
        logger.log("Task processor started with " + workerCount + " workers.");
    }

    /**
     * Graceful shutdown: stop accepting, process remaining, then stop.
     */
    public void shutdown() {
        running.set(false);
        workerPool.shutdown();
        scheduler.shutdown();
        logger.log("Shutdown initiated. Metrics: " + metrics);
    }

    // --- Inner worker class ---
    private class Worker implements Runnable {
        @Override
        public void run() {
            while (running.get() || taskQueue.size() > 0) {
                try {
                    Task task = taskQueue.take();   // blocks
                    if (task == null) break;
                    processTask(task);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        private void processTask(Task task) {
            task.setStatus(TaskStatus.PROCESSING);
            logger.log("Processing " + task);
            try {
                // Simulate work: 70% success rate
                boolean success = executeTaskLogic(task);
                if (success) {
                    task.setStatus(TaskStatus.COMPLETED);
                    metrics.incrementCompleted();
                    TaskResult result = new TaskResult(task.getId(), true, "Completed");
                    task.getFuture().complete(result);
                    logger.log("Task completed: " + result);
                } else {
                    handleFailure(task, new RuntimeException("Simulated failure"));
                }
            } catch (Exception e) {
                handleFailure(task, e);
            }
        }

        private void handleFailure(Task task, Exception e) {
            task.incrementRetry();
            if (retryPolicy.shouldRetry(task.getRetryCount())) {
                task.setStatus(TaskStatus.RETRYING);
                metrics.incrementRetried();
                long delay = retryPolicy.getDelay(task.getRetryCount());
                logger.log("Task failed, will retry in " + delay + "ms. " + task + " Error: " + e.getMessage());
                // Re-schedule the task after the delay
                scheduler.schedule(() -> {
                    try {
                        taskQueue.submit(task);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        task.getFuture().completeExceptionally(ex);
                    }
                }, delay, TimeUnit.MILLISECONDS);
            } else {
                // Final failure
                task.setStatus(TaskStatus.FAILED);
                metrics.incrementFailed();
                TaskResult result = new TaskResult(task.getId(), false, "Failed after retries: " + e.getMessage());
                task.getFuture().complete(result);
                logger.log("Task permanently failed: " + result);
            }
        }

        private boolean executeTaskLogic(Task task) {
            // Simulate random success/failure (70% chance success)
            if (Math.random() < 0.7) {
                return true;
            }
            // Simulate occasional exception
            if (Math.random() < 0.2) {
                throw new RuntimeException("Something went wrong processing task " + task.getId());
            }
            return false;
        }
    }
    public TaskMetrics getMetrics() { return metrics; }
}
