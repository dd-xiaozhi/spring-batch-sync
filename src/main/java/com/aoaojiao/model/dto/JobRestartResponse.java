package com.aoaojiao.model.dto;

/**
 * 任务重启响应数据
 */
public class JobRestartResponse {
    
    private JobStopResponse stopResult;
    private Long newExecutionId;
    private String status;
    
    public JobRestartResponse() {}
    
    public JobRestartResponse(JobStopResponse stopResult, Long newExecutionId, String status) {
        this.stopResult = stopResult;
        this.newExecutionId = newExecutionId;
        this.status = status;
    }
    
    // Getters and Setters
    public JobStopResponse getStopResult() {
        return stopResult;
    }
    
    public void setStopResult(JobStopResponse stopResult) {
        this.stopResult = stopResult;
    }
    
    public Long getNewExecutionId() {
        return newExecutionId;
    }
    
    public void setNewExecutionId(Long newExecutionId) {
        this.newExecutionId = newExecutionId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}