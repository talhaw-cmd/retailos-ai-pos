package com.example.retailosai.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sync_queue")
public class SyncQueueEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String operationId;
    private String operationType;
    private String payloadJson;
    private String status;
    private int retryCount;
    private long createdAt;

    public SyncQueueEntity(String operationId, String operationType, String payloadJson,
                            String status, int retryCount, long createdAt) {
        this.operationId = operationId;
        this.operationType = operationType;
        this.payloadJson = payloadJson;
        this.status = status;
        this.retryCount = retryCount;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getOperationId() {
        return operationId;
    }

    public String getOperationType() {
        return operationType;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}