package com.aoaojiao.service;

import com.aoaojiao.batch.lock.JobLockStrategy;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.NoSuchJobExecutionException;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 任务管理服务
 * 提供任务的启动、停止、监控等功能
 */
@Service
public class JobManagementService {

    @Resource
    private JobLauncher jobLauncher;
    
    @Resource
    private JobOperator jobOperator;
    
    @Resource
    private JobExplorer jobExplorer;
    
    @Resource
    private Map<String, Job> batchJobs;
    
    @Resource
    private JobExecutionService jobExecutionService;
    
    @Resource
    private JobLockStrategy jobLockStrategy;
    
    // 存储任务启动信息
    private final Map<Long, JobStartInfo> jobStartInfoMap = new ConcurrentHashMap<>();

    /**
     * 启动任务
     */
    public JobExecutionResult startJob(String jobName, Map<String, String> parameters) {
        // 使用 JobExecutionService 执行任务（带并发控制）
        JobExecutionService.ExecutionResult result = jobExecutionService.executeJob(jobName, parameters, "api");
        
        if (result.isRejected()) {
            return JobExecutionResult.rejected(result.getMessage());
        }
        
        if (!result.isSuccess()) {
            return JobExecutionResult.failure(result.getMessage());
        }
        
        // 记录启动信息
        JobExecution jobExecution = result.getJobExecution();
        JobStartInfo startInfo = new JobStartInfo(jobName, LocalDateTime.now(), parameters, result.getExecutionId());
        jobStartInfoMap.put(jobExecution.getId(), startInfo);
        
        return JobExecutionResult.success("任务启动成功", jobExecution, result.getExecutionId());
    }

    /**
     * 停止任务（按任务名称）
     */
    public JobStopResult stopJob(String jobName) {
        try {
            Set<Long> runningExecutions = jobOperator.getRunningExecutions(jobName);
            
            if (runningExecutions.isEmpty()) {
                return JobStopResult.failure("任务 " + jobName + " 当前没有正在运行的实例");
            }
            
            List<Long> stoppedExecutions = new ArrayList<>();
            List<String> errors = new ArrayList<>();
            
            for (Long executionId : runningExecutions) {
                try {
                    boolean stopped = jobOperator.stop(executionId);
                    if (stopped) {
                        stoppedExecutions.add(executionId);
                        // 清理启动信息并释放锁
                        JobStartInfo startInfo = jobStartInfoMap.remove(executionId);
                        if (startInfo != null && startInfo.getLockExecutionId() != null) {
                            jobExecutionService.releaseJobLock(jobName, startInfo.getLockExecutionId());
                        }
                    } else {
                        errors.add("执行ID " + executionId + " 停止失败");
                    }
                } catch (Exception e) {
                    errors.add("执行ID " + executionId + " 停止异常: " + e.getMessage());
                }
            }
            
            if (!stoppedExecutions.isEmpty()) {
                return JobStopResult.success("任务停止成功", stoppedExecutions, errors);
            } else {
                return JobStopResult.failure("任务停止失败", errors);
            }
            
        } catch (Exception e) {
            return JobStopResult.failure("停止任务时发生异常: " + e.getMessage());
        }
    }

    /**
     * 停止任务（按执行ID）
     */
    public JobStopResult stopJobExecution(Long executionId) {
        try {
            JobExecution jobExecution = jobExplorer.getJobExecution(executionId);
            
            if (jobExecution == null) {
                return JobStopResult.failure("执行ID " + executionId + " 不存在");
            }
            
            if (!jobExecution.getStatus().isRunning()) {
                return JobStopResult.failure("执行ID " + executionId + " 当前状态为 " + 
                    jobExecution.getStatus() + "，无法停止");
            }
            
            boolean stopped = jobOperator.stop(executionId);
            
            if (stopped) {
                // 清理启动信息并释放锁
                JobStartInfo startInfo = jobStartInfoMap.remove(executionId);
                if (startInfo != null && startInfo.getLockExecutionId() != null) {
                    jobExecutionService.releaseJobLock(startInfo.getJobName(), startInfo.getLockExecutionId());
                }
                return JobStopResult.success("任务执行停止成功", 
                    Collections.singletonList(executionId), Collections.emptyList());
            } else {
                return JobStopResult.failure("任务执行停止失败");
            }
            
        } catch (NoSuchJobExecutionException e) {
            return JobStopResult.failure("执行ID " + executionId + " 不存在");
        } catch (Exception e) {
            return JobStopResult.failure("停止任务执行时发生异常: " + e.getMessage());
        }
    }

    /**
     * 获取任务状态
     */
    public JobStatusInfo getJobStatus(String jobName) {
        try {
            if (!batchJobs.containsKey(jobName)) {
                return JobStatusInfo.notFound("任务 " + jobName + " 不存在");
            }
            
            Set<Long> runningExecutions = jobOperator.getRunningExecutions(jobName);
            List<JobInstance> jobInstances = jobExplorer.getJobInstances(jobName, 0, 10);
            
            List<JobExecutionInfo> executionInfos = new ArrayList<>();
            for (JobInstance instance : jobInstances) {
                List<JobExecution> executions = jobExplorer.getJobExecutions(instance);
                for (JobExecution execution : executions) {
                    JobStartInfo startInfo = jobStartInfoMap.get(execution.getId());
                    executionInfos.add(new JobExecutionInfo(execution, startInfo));
                }
            }
            
            return JobStatusInfo.success(jobName, runningExecutions, executionInfos);
            
        } catch (Exception e) {
            return JobStatusInfo.error("获取任务状态时发生异常: " + e.getMessage());
        }
    }

    /**
     * 获取所有正在运行的任务
     */
    public Map<String, Set<Long>> getRunningJobs() {
        Map<String, Set<Long>> runningJobs = new HashMap<>();
        
        for (String jobName : batchJobs.keySet()) {
            try {
                Set<Long> runningExecutions = jobOperator.getRunningExecutions(jobName);
                if (!runningExecutions.isEmpty()) {
                    runningJobs.put(jobName, runningExecutions);
                }
            } catch (Exception e) {
                // 忽略单个任务的异常，继续处理其他任务
            }
        }
        
        return runningJobs;
    }

    /**
     * 强制停止所有正在运行的任务
     */
    public Map<String, Object> forceStopAllJobs() {
        Map<String, List<Long>> stoppedJobs = new HashMap<>();
        List<String> errors = new ArrayList<>();
        
        for (String jobName : batchJobs.keySet()) {
            try {
                JobStopResult result = stopJob(jobName);
                if (result.isSuccess() && !result.getStoppedExecutions().isEmpty()) {
                    stoppedJobs.put(jobName, result.getStoppedExecutions());
                }
                if (result.getErrors() != null && !result.getErrors().isEmpty()) {
                    errors.addAll(result.getErrors());
                }
            } catch (Exception e) {
                errors.add("停止任务 " + jobName + " 时发生异常: " + e.getMessage());
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("stoppedJobs", stoppedJobs);
        result.put("stoppedJobCount", stoppedJobs.size());
        result.put("errors", errors);
        
        return result;
    }

    /**
     * 任务启动信息
     */
    public static class JobStartInfo {
        private final String jobName;
        private final LocalDateTime startTime;
        private final Map<String, String> parameters;
        private final String lockExecutionId;

        public JobStartInfo(String jobName, LocalDateTime startTime, Map<String, String> parameters) {
            this(jobName, startTime, parameters, null);
        }
        
        public JobStartInfo(String jobName, LocalDateTime startTime, Map<String, String> parameters, String lockExecutionId) {
            this.jobName = jobName;
            this.startTime = startTime;
            this.parameters = parameters;
            this.lockExecutionId = lockExecutionId;
        }

        // Getters
        public String getJobName() { return jobName; }
        public LocalDateTime getStartTime() { return startTime; }
        public Map<String, String> getParameters() { return parameters; }
        public String getLockExecutionId() { return lockExecutionId; }
    }

    /**
     * 任务执行结果
     */
    public static class JobExecutionResult {
        private final boolean success;
        private final boolean rejected;
        private final String message;
        private final JobExecution jobExecution;
        private final String lockExecutionId;

        private JobExecutionResult(boolean success, boolean rejected, String message, 
                                   JobExecution jobExecution, String lockExecutionId) {
            this.success = success;
            this.rejected = rejected;
            this.message = message;
            this.jobExecution = jobExecution;
            this.lockExecutionId = lockExecutionId;
        }

        public static JobExecutionResult success(String message, JobExecution jobExecution, String lockExecutionId) {
            return new JobExecutionResult(true, false, message, jobExecution, lockExecutionId);
        }

        public static JobExecutionResult failure(String message) {
            return new JobExecutionResult(false, false, message, null, null);
        }
        
        public static JobExecutionResult rejected(String message) {
            return new JobExecutionResult(false, true, message, null, null);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public boolean isRejected() { return rejected; }
        public String getMessage() { return message; }
        public JobExecution getJobExecution() { return jobExecution; }
        public String getLockExecutionId() { return lockExecutionId; }
    }

    /**
     * 任务停止结果
     */
    public static class JobStopResult {
        private final boolean success;
        private final String message;
        private final List<Long> stoppedExecutions;
        private final List<String> errors;

        private JobStopResult(boolean success, String message, List<Long> stoppedExecutions, List<String> errors) {
            this.success = success;
            this.message = message;
            this.stoppedExecutions = stoppedExecutions;
            this.errors = errors;
        }

        public static JobStopResult success(String message, List<Long> stoppedExecutions, List<String> errors) {
            return new JobStopResult(true, message, stoppedExecutions, errors);
        }

        public static JobStopResult failure(String message) {
            return new JobStopResult(false, message, Collections.emptyList(), Collections.emptyList());
        }

        public static JobStopResult failure(String message, List<String> errors) {
            return new JobStopResult(false, message, Collections.emptyList(), errors);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public List<Long> getStoppedExecutions() { return stoppedExecutions; }
        public List<String> getErrors() { return errors; }
    }

    /**
     * 任务状态信息
     */
    public static class JobStatusInfo {
        private final boolean success;
        private final String message;
        private final String jobName;
        private final Set<Long> runningExecutions;
        private final List<JobExecutionInfo> executionInfos;

        private JobStatusInfo(boolean success, String message, String jobName, 
                             Set<Long> runningExecutions, List<JobExecutionInfo> executionInfos) {
            this.success = success;
            this.message = message;
            this.jobName = jobName;
            this.runningExecutions = runningExecutions;
            this.executionInfos = executionInfos;
        }

        public static JobStatusInfo success(String jobName, Set<Long> runningExecutions, 
                                          List<JobExecutionInfo> executionInfos) {
            return new JobStatusInfo(true, "获取状态成功", jobName, runningExecutions, executionInfos);
        }

        public static JobStatusInfo notFound(String message) {
            return new JobStatusInfo(false, message, null, Collections.emptySet(), Collections.emptyList());
        }

        public static JobStatusInfo error(String message) {
            return new JobStatusInfo(false, message, null, Collections.emptySet(), Collections.emptyList());
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getJobName() { return jobName; }
        public Set<Long> getRunningExecutions() { return runningExecutions; }
        public List<JobExecutionInfo> getExecutionInfos() { return executionInfos; }
        public boolean isRunning() { return !runningExecutions.isEmpty(); }
    }

    /**
     * 任务执行信息
     */
    public static class JobExecutionInfo {
        private final Long executionId;
        private final BatchStatus status;
        private final LocalDateTime startTime;
        private final LocalDateTime endTime;
        private final String exitCode;
        private final boolean isRunning;
        private final JobStartInfo startInfo;

        public JobExecutionInfo(JobExecution execution, JobStartInfo startInfo) {
            this.executionId = execution.getId();
            this.status = execution.getStatus();
            this.startTime = execution.getStartTime();
            this.endTime = execution.getEndTime();
            this.exitCode = execution.getExitStatus().getExitCode();
            this.isRunning = execution.getStatus().isRunning();
            this.startInfo = startInfo;
        }

        // Getters
        public Long getExecutionId() { return executionId; }
        public BatchStatus getStatus() { return status; }
        public LocalDateTime getStartTime() { return startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public String getExitCode() { return exitCode; }
        public boolean isRunning() { return isRunning; }
        public JobStartInfo getStartInfo() { return startInfo; }
    }
}