package com.aoaojiao.model.dto;

import java.util.List;

/**
 * 任务停止响应数据
 */
public class JobStopResponse {
    
    private List<Long> stoppedExecutions;
    private Integer stoppedCount;
    private List<String> errors;
    
    public JobStopResponse() {}
    
    public JobStopResponse(List<Long> stoppedExecutions, List<String> errors) {
        this.stoppedExecutions = stoppedExecutions;
        this.stoppedCount = stoppedExecutions != null ? stoppedExecutions.size() : 0;
        this.errors = errors;
    }
    
    // Getters and Setters
    public List<Long> getStoppedExecutions() {
        return stoppedExecutions;
    }
    
    public void setStoppedExecutions(List<Long> stoppedExecutions) {
        this.stoppedExecutions = stoppedExecutions;
        this.stoppedCount = stoppedExecutions != null ? stoppedExecutions.size() : 0;
    }
    
    public Integer getStoppedCount() {
        return stoppedCount;
    }
    
    public void setStoppedCount(Integer stoppedCount) {
        this.stoppedCount = stoppedCount;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}