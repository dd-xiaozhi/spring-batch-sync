package com.aoaojiao.model.dto;

import com.aoaojiao.service.JobManagementService;

import java.util.List;
import java.util.Set;

/**
 * 任务状态响应数据
 */
public class JobStatusResponse {
    
    private String jobName;
    private Boolean isRunning;
    private Set<Long> runningExecutions;
    private Integer runningCount;
    private List<JobManagementService.JobExecutionInfo> recentExecutions;
    
    public JobStatusResponse() {}
    
    public JobStatusResponse(String jobName, Boolean isRunning, Set<Long> runningExecutions, 
                           List<JobManagementService.JobExecutionInfo> recentExecutions) {
        this.jobName = jobName;
        this.isRunning = isRunning;
        this.runningExecutions = runningExecutions;
        this.runningCount = runningExecutions != null ? runningExecutions.size() : 0;
        this.recentExecutions = recentExecutions;
    }
    
    // Getters and Setters
    public String getJobName() {
        return jobName;
    }
    
    public void setJobName(String jobName) {
        this.jobName = jobName;
    }
    
    public Boolean getIsRunning() {
        return isRunning;
    }
    
    public void setIsRunning(Boolean isRunning) {
        this.isRunning = isRunning;
    }
    
    public Set<Long> getRunningExecutions() {
        return runningExecutions;
    }
    
    public void setRunningExecutions(Set<Long> runningExecutions) {
        this.runningExecutions = runningExecutions;
        this.runningCount = runningExecutions != null ? runningExecutions.size() : 0;
    }
    
    public Integer getRunningCount() {
        return runningCount;
    }
    
    public void setRunningCount(Integer runningCount) {
        this.runningCount = runningCount;
    }
    
    public List<JobManagementService.JobExecutionInfo> getRecentExecutions() {
        return recentExecutions;
    }
    
    public void setRecentExecutions(List<JobManagementService.JobExecutionInfo> recentExecutions) {
        this.recentExecutions = recentExecutions;
    }
}