package com.diffuflow.api.dto;

import com.diffuflow.task.GenerationTask;
import com.diffuflow.task.TaskStatus;
import java.time.Instant;

public class TaskResponse {

    private String id;
    private String userId;
    private TaskStatus status;
    private String promptZh;
    private String promptEn;
    private boolean vip;
    private long costCents;
    private String errorMessage;
    private Instant createdAt;
    private Instant updatedAt;

    public static TaskResponse from(GenerationTask t) {
        TaskResponse r = new TaskResponse();
        r.id = t.getId();
        r.userId = t.getUserId();
        r.status = t.getStatus();
        r.promptZh = t.getPromptZh();
        r.promptEn = t.getPromptEn();
        r.vip = t.isVip();
        r.costCents = t.getCostCents();
        r.errorMessage = t.getErrorMessage();
        r.createdAt = t.getCreatedAt();
        r.updatedAt = t.getUpdatedAt();
        return r;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getPromptZh() {
        return promptZh;
    }

    public String getPromptEn() {
        return promptEn;
    }

    public boolean isVip() {
        return vip;
    }

    public long getCostCents() {
        return costCents;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
