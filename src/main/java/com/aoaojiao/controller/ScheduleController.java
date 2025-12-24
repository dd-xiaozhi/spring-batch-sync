package com.aoaojiao.controller;

import com.aoaojiao.model.dto.ApiResponse;
import com.aoaojiao.model.entity.ScheduleJobInfo;
import com.aoaojiao.model.dto.ScheduleStatsResponse;
import com.aoaojiao.service.ScheduleManagementService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;
import java.util.Optional;

/**
 * 定时任务管理控制器
 * 提供REST接口来查看和管理定时任务
 * 只负责参数接收、校验和响应处理，业务逻辑委托给Service层
 */
@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    @Resource
    private ScheduleManagementService scheduleManagementService;

    /**
     * 获取所有定时任务的配置信息
     */
    @GetMapping("/jobs")
    public ApiResponse<Map<String, ScheduleJobInfo>> getScheduledJobs() {
        try {
            Map<String, ScheduleJobInfo> result = scheduleManagementService.getAllScheduledJobs();
            return ApiResponse.success("获取定时任务配置成功", result);
        } catch (Exception e) {
            return ApiResponse.failure("获取定时任务配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取启用定时任务的任务列表
     */
    @GetMapping("/enabled")
    public ApiResponse<Map<String, ScheduleJobInfo>> getEnabledScheduledJobs() {
        try {
            Map<String, ScheduleJobInfo> result = scheduleManagementService.getEnabledScheduledJobs();
            return ApiResponse.success("获取启用的定时任务成功", result);
        } catch (Exception e) {
            return ApiResponse.failure("获取启用的定时任务失败: " + e.getMessage());
        }
    }

    /**
     * 获取指定任务的定时配置
     */
    @GetMapping("/job/{jobName}")
    public ApiResponse<ScheduleJobInfo> getJobScheduleInfo(@PathVariable String jobName) {
        // 参数校验
        if (jobName == null || jobName.trim().isEmpty()) {
            return ApiResponse.failure("任务名称不能为空");
        }
        
        try {
            Optional<ScheduleJobInfo> jobInfo = scheduleManagementService.getJobScheduleInfo(jobName.trim());
            
            if (jobInfo.isPresent()) {
                return ApiResponse.success("获取任务定时配置成功", jobInfo.get());
            } else {
                return ApiResponse.failure("任务不存在: " + jobName);
            }
        } catch (Exception e) {
            return ApiResponse.failure("获取任务定时配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取定时任务统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<ScheduleStatsResponse> getScheduleStats() {
        try {
            ScheduleStatsResponse stats = scheduleManagementService.getScheduleStats();
            return ApiResponse.success("获取定时任务统计成功", stats);
        } catch (Exception e) {
            return ApiResponse.failure("获取定时任务统计失败: " + e.getMessage());
        }
    }

    /**
     * 重新打印定时任务注册情况
     */
    @PostMapping("/refresh")
    public ApiResponse<String> refreshScheduleInfo() {
        try {
            scheduleManagementService.refreshScheduleInfo();
            return ApiResponse.success("定时任务信息已刷新，请查看控制台输出");
        } catch (Exception e) {
            return ApiResponse.failure("刷新定时任务信息失败: " + e.getMessage());
        }
    }
}