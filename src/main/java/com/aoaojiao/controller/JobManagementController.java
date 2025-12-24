package com.aoaojiao.controller;

import com.aoaojiao.model.dto.ApiResponse;
import com.aoaojiao.model.dto.JobExecutionResponse;
import com.aoaojiao.model.dto.JobRestartResponse;
import com.aoaojiao.model.dto.JobStatusResponse;
import com.aoaojiao.model.dto.JobStopResponse;
import com.aoaojiao.model.dto.RunningJobsResponse;
import com.aoaojiao.model.dto.StopAllJobsResponse;
import com.aoaojiao.service.JobExecutionService;
import com.aoaojiao.service.JobManagementService;
import org.springframework.batch.core.Job;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 任务管理控制器
 * 提供增强的任务管理功能
 */
@RestController
@RequestMapping("/job")
public class JobManagementController {

    @Resource
    private JobManagementService jobManagementService;

    @Resource
    private JobExecutionService jobExecutionService;

    @Resource
    private Map<String, Job> batchJobs;

    /**
     * 获取所有已注册的任务
     */
    @GetMapping("/jobs")
    public ApiResponse<Map<String, String>> getAllJobs() {
        Map<String, String> jobs = batchJobs.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> entry.getValue().getName()
                ));
        return ApiResponse.success("获取任务列表成功", jobs);
    }

    /**
     * 启动任务（支持自定义参数）
     */
    @PostMapping("/start/{jobName}")
    public ApiResponse<JobExecutionResponse> startJob(@PathVariable String jobName,
                                                      @RequestBody(required = false) Map<String, String> parameters) {
        JobManagementService.JobExecutionResult result = jobManagementService.startJob(jobName, parameters);

        if (result.isRejected()) {
            return ApiResponse.rejected(result.getMessage());
        }
        
        if (result.isSuccess() && result.getJobExecution() != null) {
            JobExecutionResponse data = new JobExecutionResponse(
                result.getJobExecution().getId(),
                result.getJobExecution().getStatus().toString(),
                result.getJobExecution().getStartTime()
            );
            return ApiResponse.success(result.getMessage(), data);
        } else {
            return ApiResponse.failure(result.getMessage());
        }
    }

    /**
     * 停止任务（按任务名称）
     */
    @PostMapping("/stop/{jobName}")
    public ApiResponse<JobStopResponse> stopJob(@PathVariable String jobName) {
        JobManagementService.JobStopResult result = jobManagementService.stopJob(jobName);

        if (result.isSuccess()) {
            JobStopResponse data = new JobStopResponse(result.getStoppedExecutions(), result.getErrors());
            return ApiResponse.success(result.getMessage(), data);
        } else {
            return ApiResponse.failure(result.getMessage());
        }
    }

    /**
     * 停止任务执行（按执行ID）
     */
    @PostMapping("/stop/execution/{executionId}")
    public ApiResponse<JobStopResponse> stopJobExecution(@PathVariable Long executionId) {
        JobManagementService.JobStopResult result = jobManagementService.stopJobExecution(executionId);

        if (result.isSuccess()) {
            JobStopResponse data = new JobStopResponse(result.getStoppedExecutions(), result.getErrors());
            return ApiResponse.success(result.getMessage(), data);
        } else {
            return ApiResponse.failure(result.getMessage());
        }
    }

    /**
     * 获取任务状态
     */
    @GetMapping("/status/{jobName}")
    public ApiResponse<JobStatusResponse> getJobStatus(@PathVariable String jobName) {
        JobManagementService.JobStatusInfo statusInfo = jobManagementService.getJobStatus(jobName);

        if (statusInfo.isSuccess()) {
            JobStatusResponse data = new JobStatusResponse(
                statusInfo.getJobName(),
                statusInfo.isRunning(),
                statusInfo.getRunningExecutions(),
                statusInfo.getExecutionInfos()
            );
            return ApiResponse.success(statusInfo.getMessage(), data);
        } else {
            return ApiResponse.failure(statusInfo.getMessage());
        }
    }

    /**
     * 获取所有正在运行的任务
     */
    @GetMapping("/running")
    public ApiResponse<RunningJobsResponse> getRunningJobs() {
        Map<String, Set<Long>> runningJobs = jobManagementService.getRunningJobs();
        RunningJobsResponse data = new RunningJobsResponse(runningJobs);
        return ApiResponse.success("获取正在运行的任务成功", data);
    }

    /**
     * 强制停止所有正在运行的任务
     */
    @PostMapping("/stop/all")
    public ApiResponse<StopAllJobsResponse> stopAllJobs() {
        Map<String, Object> result = jobManagementService.forceStopAllJobs();
        
        @SuppressWarnings("unchecked")
        Map<String, java.util.List<Long>> stoppedJobs = (Map<String, java.util.List<Long>>) result.get("stoppedJobs");
        @SuppressWarnings("unchecked")
        java.util.List<String> errors = (java.util.List<String>) result.get("errors");
        
        StopAllJobsResponse data = new StopAllJobsResponse(stoppedJobs, errors);
        return ApiResponse.success("批量停止任务完成", data);
    }

    /**
     * 重启任务（先停止再启动）
     */
    @PostMapping("/restart/{jobName}")
    public ApiResponse<JobRestartResponse> restartJob(@PathVariable String jobName,
                                                      @RequestBody(required = false) Map<String, String> parameters) {
        // 先尝试停止任务
        JobManagementService.JobStopResult stopResult = jobManagementService.stopJob(jobName);

        // 等待一段时间确保任务完全停止
        try {
            Thread.sleep(1000); // 等待1秒
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 启动任务
        JobManagementService.JobExecutionResult startResult = jobManagementService.startJob(jobName, parameters);

        if (startResult.isSuccess()) {
            JobStopResponse stopData = new JobStopResponse(stopResult.getStoppedExecutions(), stopResult.getErrors());
            JobRestartResponse data = new JobRestartResponse(
                stopData,
                startResult.getJobExecution() != null ? startResult.getJobExecution().getId() : null,
                startResult.getJobExecution() != null ? startResult.getJobExecution().getStatus().toString() : null
            );
            return ApiResponse.success(startResult.getMessage(), data);
        } else {
            return ApiResponse.failure(startResult.getMessage());
        }
    }

    /**
     * 获取任务执行历史
     */
    @GetMapping("/history/{jobName}")
    public ApiResponse<JobStatusResponse> getJobHistory(@PathVariable String jobName) {
        JobManagementService.JobStatusInfo statusInfo = jobManagementService.getJobStatus(jobName);

        if (statusInfo.isSuccess()) {
            JobStatusResponse data = new JobStatusResponse(
                statusInfo.getJobName(),
                statusInfo.isRunning(),
                statusInfo.getRunningExecutions(),
                statusInfo.getExecutionInfos()
            );
            return ApiResponse.success(statusInfo.getMessage(), data);
        } else {
            return ApiResponse.failure(statusInfo.getMessage());
        }
    }
    
    /**
     * 检查任务是否被锁定
     */
    @GetMapping("/lock/{jobName}")
    public ApiResponse<Map<String, Object>> getJobLockStatus(@PathVariable String jobName) {
        boolean isLocked = jobExecutionService.isJobLocked(jobName);
        String lockHolder = jobExecutionService.getJobLockHolder(jobName);
        
        Map<String, Object> data = Map.of(
            "jobName", jobName,
            "isLocked", isLocked,
            "lockHolder", lockHolder != null ? lockHolder : ""
        );
        
        return ApiResponse.success("获取锁状态成功", data);
    }
    
    /**
     * 强制释放任务锁
     */
    @PostMapping("/lock/release/{jobName}")
    public ApiResponse<String> forceReleaseLock(@PathVariable String jobName) {
        boolean released = jobExecutionService.forceUnlockJob(jobName);
        
        if (released) {
            return ApiResponse.success("任务锁已释放");
        } else {
            return ApiResponse.failure("任务锁释放失败或锁不存在");
        }
    }
}