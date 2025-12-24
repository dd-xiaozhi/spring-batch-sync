package com.aoaojiao.service;

import com.aoaojiao.batch.template.AbstractBatchJob;
import com.aoaojiao.model.entity.ScheduleJobInfo;
import com.aoaojiao.model.dto.ScheduleStatsResponse;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 定时任务管理服务
 * 处理定时任务相关的业务逻辑
 */
@Service
public class ScheduleManagementService {

    @Resource
    private ApplicationContext applicationContext;
    
    @Resource
    private CronExpressionService cronExpressionService;
    
    @Resource
    private BatchScheduleService batchScheduleService;

    /**
     * 获取所有定时任务的配置信息
     */
    public Map<String, ScheduleJobInfo> getAllScheduledJobs() {
        Map<String, AbstractBatchJob> batchJobBeans = applicationContext.getBeansOfType(AbstractBatchJob.class);
        Map<String, ScheduleJobInfo> result = new HashMap<>();
        
        for (Map.Entry<String, AbstractBatchJob> entry : batchJobBeans.entrySet()) {
            AbstractBatchJob<?, ?> batchJob = entry.getValue();
            String jobName = batchJob.getJobName();
            
            ScheduleJobInfo jobInfo = createScheduleJobInfo(batchJob);
            result.put(jobName, jobInfo);
        }
        
        return result;
    }

    /**
     * 获取启用定时任务的任务列表
     */
    public Map<String, ScheduleJobInfo> getEnabledScheduledJobs() {
        Map<String, AbstractBatchJob> batchJobBeans = applicationContext.getBeansOfType(AbstractBatchJob.class);
        Map<String, ScheduleJobInfo> result = new HashMap<>();
        
        for (Map.Entry<String, AbstractBatchJob> entry : batchJobBeans.entrySet()) {
            AbstractBatchJob<?, ?> batchJob = entry.getValue();
            
            if (batchJob.isScheduleEnabled()) {
                String jobName = batchJob.getJobName();
                ScheduleJobInfo jobInfo = createScheduleJobInfo(batchJob);
                result.put(jobName, jobInfo);
            }
        }
        
        return result;
    }

    /**
     * 获取指定任务的定时配置
     */
    public Optional<ScheduleJobInfo> getJobScheduleInfo(String jobName) {
        Map<String, AbstractBatchJob> batchJobBeans = applicationContext.getBeansOfType(AbstractBatchJob.class);
        
        for (AbstractBatchJob<?, ?> batchJob : batchJobBeans.values()) {
            if (batchJob.getJobName().equals(jobName)) {
                return Optional.of(createScheduleJobInfo(batchJob));
            }
        }
        
        return Optional.empty();
    }

    /**
     * 获取定时任务统计信息
     */
    public ScheduleStatsResponse getScheduleStats() {
        Map<String, AbstractBatchJob> batchJobBeans = applicationContext.getBeansOfType(AbstractBatchJob.class);
        
        int totalJobs = batchJobBeans.size();
        int scheduledJobs = 0;
        
        for (AbstractBatchJob<?, ?> batchJob : batchJobBeans.values()) {
            if (batchJob.isScheduleEnabled()) {
                scheduledJobs++;
            }
        }
        
        return new ScheduleStatsResponse(totalJobs, scheduledJobs, LocalDateTime.now().toString());
    }

    /**
     * 刷新定时任务信息
     */
    public void refreshScheduleInfo() {
        batchScheduleService.printScheduledJobs();
    }

    /**
     * 创建定时任务信息对象
     */
    private ScheduleJobInfo createScheduleJobInfo(AbstractBatchJob<?, ?> batchJob) {
        String jobName = batchJob.getJobName();
        ScheduleJobInfo jobInfo = new ScheduleJobInfo(jobName, batchJob.isScheduleEnabled(), batchJob.getJobDescription());
        
        if (batchJob.isScheduleEnabled()) {
            String cronExpression = batchJob.getScheduleCron();
            String timeZone = batchJob.getScheduleZone();
            
            jobInfo.setCronExpression(cronExpression);
            jobInfo.setTimeZone(timeZone);
            jobInfo.setNextExecutionTime(cronExpressionService.getNextExecutionTime(cronExpression, timeZone));
        }
        
        return jobInfo;
    }
}