package com.aoaojiao.model.dto;

import java.util.List;
import java.util.Map;

/**
 * 停止所有任务响应数据
 */
public class StopAllJobsResponse {
    
    private Map<String, List<Long>> stoppedJobs;
    private Integer stoppedJobCount;
    private List<String> errors;
    
    public StopAllJobsResponse() {}
    
    public StopAllJobsResponse(Map<String, List<Long>> stoppedJobs, List<String> errors) {
        this.stoppedJobs = stoppedJobs;
        this.stoppedJobCount = stoppedJobs != null ? stoppedJobs.size() : 0;
        this.errors = errors;
    }
    
    // Getters and Setters
    public Map<String, List<Long>> getStoppedJobs() {
        return stoppedJobs;
    }
    
    public void setStoppedJobs(Map<String, List<Long>> stoppedJobs) {
        this.stoppedJobs = stoppedJobs;
        this.stoppedJobCount = stoppedJobs != null ? stoppedJobs.size() : 0;
    }
    
    public Integer getStoppedJobCount() {
        return stoppedJobCount;
    }
    
    public void setStoppedJobCount(Integer stoppedJobCount) {
        this.stoppedJobCount = stoppedJobCount;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}