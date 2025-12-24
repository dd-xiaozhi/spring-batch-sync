package com.aoaojiao.model.dto;

/**
 * 定时任务统计响应数据
 */
public class ScheduleStatsResponse {
    
    private Integer totalJobs;
    private Integer scheduledJobs;
    private Integer unscheduledJobs;
    private String currentTime;
    
    public ScheduleStatsResponse() {}
    
    public ScheduleStatsResponse(Integer totalJobs, Integer scheduledJobs, String currentTime) {
        this.totalJobs = totalJobs;
        this.scheduledJobs = scheduledJobs;
        this.unscheduledJobs = totalJobs - scheduledJobs;
        this.currentTime = currentTime;
    }
    
    // Getters and Setters
    public Integer getTotalJobs() {
        return totalJobs;
    }
    
    public void setTotalJobs(Integer totalJobs) {
        this.totalJobs = totalJobs;
        if (scheduledJobs != null) {
            this.unscheduledJobs = totalJobs - scheduledJobs;
        }
    }
    
    public Integer getScheduledJobs() {
        return scheduledJobs;
    }
    
    public void setScheduledJobs(Integer scheduledJobs) {
        this.scheduledJobs = scheduledJobs;
        if (totalJobs != null) {
            this.unscheduledJobs = totalJobs - scheduledJobs;
        }
    }
    
    public Integer getUnscheduledJobs() {
        return unscheduledJobs;
    }
    
    public void setUnscheduledJobs(Integer unscheduledJobs) {
        this.unscheduledJobs = unscheduledJobs;
    }
    
    public String getCurrentTime() {
        return currentTime;
    }
    
    public void setCurrentTime(String currentTime) {
        this.currentTime = currentTime;
    }
}