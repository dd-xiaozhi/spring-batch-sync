package com.aoaojiao.service;

import com.aoaojiao.batch.lock.ConcurrencyMode;
import com.aoaojiao.batch.lock.JobLockStrategy;
import com.aoaojiao.batch.template.AbstractBatchJob;
import jakarta.annotation.Resource;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 任务执行服务
 * 封装任务执行逻辑，包含并发控制
 */
@Service
public class JobExecutionService {
    
    @Resource
    private ApplicationContext applicationContext;
    
    @Resource
    private JobLauncher jobLauncher;
    
    @Resource
    private Map<String, Job> batchJobs;
    
    @Resource
    private JobLockStrategy jobLockStrategy;
    
    /**
     * 执行任务（带并发控制）
     * 
     * @param jobName 任务名称
     * @param parameters 任务参数
     * @param trigger 触发方式（api/scheduled）
     * @return 执行结果
     */
    public ExecutionResult executeJob(String jobName, Map<String, String> parameters, String trigger) {
        // 获取 Job 实例
        Job job = batchJobs.get(jobName);
        if (job == null) {
            return ExecutionResult.failure("任务 " + jobName + " 不存在");
        }
        
        // 获取 AbstractBatchJob 实例以读取配置
        AbstractBatchJob<?, ?> batchJob = findBatchJob(jobName);
        ConcurrencyMode concurrencyMode = batchJob != null ? 
            batchJob.getConcurrencyMode() : ConcurrencyMode.ALLOW_MULTIPLE;
        
        String executionId = UUID.randomUUID().toString();
        boolean lockAcquired = false;
        
        try {
            // 根据并发模式处理
            if (concurrencyMode != ConcurrencyMode.ALLOW_MULTIPLE) {
                lockAcquired = handleConcurrencyControl(jobName, executionId, batchJob, concurrencyMode);
                if (!lockAcquired) {
                    String holder = jobLockStrategy.getLockHolder(jobName);
                    return ExecutionResult.rejected("任务 " + jobName + " 正在执行中，当前执行ID: " + holder);
                }
            }
            
            // 构建任务参数
            JobParameters jobParameters = buildJobParameters(parameters, trigger, executionId);
            
            // 执行任务
            JobExecution jobExecution = jobLauncher.run(job, jobParameters);
            
            return ExecutionResult.success("任务启动成功", jobExecution, executionId);
            
        } catch (Exception e) {
            // 发生异常时释放锁
            if (lockAcquired) {
                jobLockStrategy.unlock(jobName, executionId);
            }
            return ExecutionResult.failure("任务执行失败: " + e.getMessage());
        }
    }
    
    /**
     * 任务执行完成后释放锁
     * 应在任务完成后调用
     */
    public void releaseJobLock(String jobName, String executionId) {
        if (executionId != null) {
            jobLockStrategy.unlock(jobName, executionId);
        }
    }
    
    /**
     * 检查任务是否正在执行（被锁定）
     */
    public boolean isJobLocked(String jobName) {
        return jobLockStrategy.isLocked(jobName);
    }
    
    /**
     * 获取任务锁持有者
     */
    public String getJobLockHolder(String jobName) {
        return jobLockStrategy.getLockHolder(jobName);
    }
    
    /**
     * 强制释放任务锁
     */
    public boolean forceUnlockJob(String jobName) {
        return jobLockStrategy.forceUnlock(jobName);
    }
    
    private boolean handleConcurrencyControl(String jobName, String executionId, 
                                             AbstractBatchJob<?, ?> batchJob, 
                                             ConcurrencyMode mode) {
        long lockTimeout = batchJob != null ? batchJob.getLockTimeoutMs() : 3600000L;
        
        if (mode == ConcurrencyMode.SINGLE_INSTANCE_REJECT) {
            return jobLockStrategy.tryLock(jobName, executionId, lockTimeout);
        }
        
        if (mode == ConcurrencyMode.SINGLE_INSTANCE_WAIT) {
            long waitTimeout = batchJob != null ? batchJob.getWaitTimeoutMs() : 30000L;
            long startTime = System.currentTimeMillis();
            
            while (System.currentTimeMillis() - startTime < waitTimeout) {
                if (jobLockStrategy.tryLock(jobName, executionId, lockTimeout)) {
                    return true;
                }
                try {
                    Thread.sleep(100); // 每100ms重试一次
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            return false;
        }
        
        return true;
    }
    
    private AbstractBatchJob<?, ?> findBatchJob(String jobName) {
        Map<String, AbstractBatchJob> batchJobBeans = applicationContext.getBeansOfType(AbstractBatchJob.class);
        
        for (AbstractBatchJob<?, ?> batchJob : batchJobBeans.values()) {
            if (batchJob.getJobName().equals(jobName)) {
                return batchJob;
            }
        }
        return null;
    }
    
    private JobParameters buildJobParameters(Map<String, String> parameters, String trigger, String executionId) {
        JobParametersBuilder builder = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .addString("trigger", trigger)
                .addString("executionId", executionId)
                .addString("executionTime", LocalDateTime.now().toString());
        
        if (parameters != null) {
            for (Map.Entry<String, String> entry : parameters.entrySet()) {
                builder.addString(entry.getKey(), entry.getValue());
            }
        }
        
        return builder.toJobParameters();
    }
    
    /**
     * 执行结果
     */
    public static class ExecutionResult {
        private final boolean success;
        private final boolean rejected;
        private final String message;
        private final JobExecution jobExecution;
        private final String executionId;
        
        private ExecutionResult(boolean success, boolean rejected, String message, 
                               JobExecution jobExecution, String executionId) {
            this.success = success;
            this.rejected = rejected;
            this.message = message;
            this.jobExecution = jobExecution;
            this.executionId = executionId;
        }
        
        public static ExecutionResult success(String message, JobExecution jobExecution, String executionId) {
            return new ExecutionResult(true, false, message, jobExecution, executionId);
        }
        
        public static ExecutionResult failure(String message) {
            return new ExecutionResult(false, false, message, null, null);
        }
        
        public static ExecutionResult rejected(String message) {
            return new ExecutionResult(false, true, message, null, null);
        }
        
        public boolean isSuccess() { return success; }
        public boolean isRejected() { return rejected; }
        public String getMessage() { return message; }
        public JobExecution getJobExecution() { return jobExecution; }
        public String getExecutionId() { return executionId; }
    }
}
