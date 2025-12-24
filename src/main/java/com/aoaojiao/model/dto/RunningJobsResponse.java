package com.aoaojiao.model.dto;

import java.util.Map;
import java.util.Set;

/**
 * 正在运行的任务响应数据
 */
public class RunningJobsResponse {
    
    private Map<String, Set<Long>> runningJobs;
    private Integer totalRunningJobs;
    
    public RunningJobsResponse() {}
    
    public RunningJobsResponse(Map<String, Set<Long>> runningJobs) {
        this.runningJobs = runningJobs;
        this.totalRunningJobs = runningJobs != null ? runningJobs.size() : 0;
    }
    
    // Getters and Setters
    public Map<String, Set<Long>> getRunningJobs() {
        return runningJobs;
    }
    
    public void setRunningJobs(Map<String, Set<Long>> runningJobs) {
        this.runningJobs = runningJobs;
        this.totalRunningJobs = runningJobs != null ? runningJobs.size() : 0;
    }
    
    public Integer getTotalRunningJobs() {
        return totalRunningJobs;
    }
    
    public void setTotalRunningJobs(Integer totalRunningJobs) {
        this.totalRunningJobs = totalRunningJobs;
    }
}