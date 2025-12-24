package com.aoaojiao.model.entity;

/**
 * 定时任务信息
 */
public class ScheduleJobInfo {
    
    private String jobName;
    private Boolean scheduleEnabled;
    private String cronExpression;
    private String timeZone;
    private String description;
    private String nextExecutionTime;
    
    public ScheduleJobInfo() {}
    
    public ScheduleJobInfo(String jobName, Boolean scheduleEnabled, String description) {
        this.jobName = jobName;
        this.scheduleEnabled = scheduleEnabled;
        this.description = description;
    }
    
    // Getters and Setters
    public String getJobName() {
        return jobName;
    }
    
    public void setJobName(String jobName) {
        this.jobName = jobName;
    }
    
    public Boolean getScheduleEnabled() {
        return scheduleEnabled;
    }
    
    public void setScheduleEnabled(Boolean scheduleEnabled) {
        this.scheduleEnabled = scheduleEnabled;
    }
    
    public String getCronExpression() {
        return cronExpression;
    }
    
    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }
    
    public String getTimeZone() {
        return timeZone;
    }
    
    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getNextExecutionTime() {
        return nextExecutionTime;
    }
    
    public void setNextExecutionTime(String nextExecutionTime) {
        this.nextExecutionTime = nextExecutionTime;
    }
}