package com.aoaojiao.service;

import com.aoaojiao.batch.template.AbstractBatchJob;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * 批处理任务定时调度服务
 * 自动为启用定时任务的批处理任务注册定时调度
 */
@Service
public class BatchScheduleService implements SchedulingConfigurer {

    @Resource
    private ApplicationContext applicationContext;
    
    @Resource
    private JobLauncher jobLauncher;
    
    @Resource
    private Map<String, Job> batchJobs;
    
    @Resource
    private JobExecutionService jobExecutionService;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        // 设置线程池，避免定时任务阻塞
        taskRegistrar.setScheduler(Executors.newScheduledThreadPool(5));
        
        // 注册所有启用定时任务的批处理任务
        registerScheduledJobs(taskRegistrar);
    }

    private void registerScheduledJobs(ScheduledTaskRegistrar taskRegistrar) {
        // 获取所有AbstractBatchJob实例
        Map<String, AbstractBatchJob> batchJobBeans = applicationContext.getBeansOfType(AbstractBatchJob.class);
        
        for (Map.Entry<String, AbstractBatchJob> entry : batchJobBeans.entrySet()) {
            AbstractBatchJob<?, ?> batchJob = entry.getValue();
            
            // 检查是否启用定时任务
            if (batchJob.isScheduleEnabled()) {
                registerScheduledJob(taskRegistrar, batchJob);
            }
        }
    }

    private void registerScheduledJob(ScheduledTaskRegistrar taskRegistrar, AbstractBatchJob<?, ?> batchJob) {
        String jobName = batchJob.getJobName();
        String cronExpression = batchJob.getScheduleCron();
        String timeZone = batchJob.getScheduleZone();
        
        System.out.println("注册定时任务: " + jobName + " - Cron: " + cronExpression + " - 时区: " + timeZone);
        
        // 创建定时任务
        Runnable task = () -> executeScheduledJob(batchJob);
        
        // 注册定时任务
        taskRegistrar.addTriggerTask(task, new CronTrigger(cronExpression, ZoneId.of(timeZone)));
    }

    private void executeScheduledJob(AbstractBatchJob<?, ?> batchJob) {
        String jobName = batchJob.getJobName();
        boolean success = false;
        String message = "";
        String executionId = null;
        
        try {
            System.out.println("开始执行定时任务: " + jobName + " - " + LocalDateTime.now());
            
            // 执行前回调
            batchJob.beforeScheduledExecution();
            
            // 使用 JobExecutionService 执行任务（带并发控制）
            JobExecutionService.ExecutionResult result = jobExecutionService.executeJob(jobName, null, "scheduled");
            
            if (result.isRejected()) {
                System.out.println("定时任务被拒绝（已有实例在运行）: " + jobName + " - " + result.getMessage());
                success = false;
                message = result.getMessage();
                return;
            }
            
            if (!result.isSuccess()) {
                throw new RuntimeException(result.getMessage());
            }
            
            executionId = result.getExecutionId();
            var jobExecution = result.getJobExecution();
            
            success = jobExecution.getStatus().isUnsuccessful() == false;
            message = "任务执行" + (success ? "成功" : "失败") + ": " + jobExecution.getStatus();
            
            System.out.println("定时任务执行完成: " + jobName + " - 状态: " + jobExecution.getStatus());
            
        } catch (Exception e) {
            success = false;
            message = "任务执行异常: " + e.getMessage();
            System.err.println("定时任务执行失败: " + jobName + " - " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 执行后回调
            batchJob.afterScheduledExecution(success, message);
            
            // 注意：锁会在任务完成后自动释放或超时释放
            // 如果需要立即释放，可以在这里调用 jobExecutionService.releaseJobLock(jobName, executionId)
        }
    }

    /**
     * 获取所有已注册的定时任务信息
     */
    public void printScheduledJobs() {
        Map<String, AbstractBatchJob> batchJobBeans = applicationContext.getBeansOfType(AbstractBatchJob.class);
        
        System.out.println("=== 定时任务注册情况 ===");
        for (Map.Entry<String, AbstractBatchJob> entry : batchJobBeans.entrySet()) {
            AbstractBatchJob<?, ?> batchJob = entry.getValue();
            String jobName = batchJob.getJobName();
            
            if (batchJob.isScheduleEnabled()) {
                System.out.println(jobName + " - Cron: " + batchJob.getScheduleCron() + " - 时区: " + batchJob.getScheduleZone());
            } else {
                System.out.println(jobName + " - 未启用定时任务");
            }
        }
        System.out.println("========================");
    }

    @PostConstruct
    public void init() {
        // 应用启动后打印定时任务注册情况
        printScheduledJobs();
    }
}