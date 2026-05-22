package com.taskengine;

public class TaskResult {
    private final int taskId;
    private final boolean success;
    private final String message;

    public TaskResult(int taskId, boolean success, String message) {
        this.taskId = taskId;
        this.success = success;
        this.message = message;
    }

    public int getTaskId() { return taskId; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }

    @Override
    public String toString() {
        return "TaskResult{taskId=" + taskId + ", success=" + success + ", message='" + message + "'}";
    }
}