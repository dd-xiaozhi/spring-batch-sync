package com.aoaojiao.model.dto;

import java.time.LocalDateTime;

/**
 * 任务执行响应数据
 */
public class JobExecutionResponse {
    
    private Long executionId;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    
    public JobExecutionResponse() {}
    
    public JobExecutionResponse(Long executionId, String status, LocalDateTime startTime) {
        this.executionId = executionId;
        this.status = status;
        this.startTime = startTime;
    }
    
    // Getters and Setters
    public Long getExecutionId() {
        return executionId;
    }
    
    public void setExecutionId(Long executionId) {
        this.executionId = executionId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}