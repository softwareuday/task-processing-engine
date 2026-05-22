package com.taskengine;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class TaskQueue {
    private final BlockingQueue<Task> queue;

    public TaskQueue(int capacity) {
        this.queue = new LinkedBlockingQueue<>(capacity);
    }

    public void submit(Task task) throws InterruptedException {
        queue.put(task);  // blocks if full
    }

    public Task take() throws InterruptedException {
        return queue.take();  // blocks if empty
    }

    public int size() {
        return queue.size();
    }
}