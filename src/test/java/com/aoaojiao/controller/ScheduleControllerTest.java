package com.aoaojiao.controller;

import com.aoaojiao.model.dto.ApiResponse;
import com.aoaojiao.model.dto.ScheduleStatsResponse;
import com.aoaojiao.model.entity.ScheduleJobInfo;
import com.aoaojiao.service.ScheduleManagementService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * ScheduleController 单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ScheduleController 测试")
class ScheduleControllerTest {

    @Mock
    private ScheduleManagementService scheduleManagementService;

    @InjectMocks
    private ScheduleController controller;

    @Nested
    @DisplayName("getScheduledJobs 测试")
    class GetScheduledJobsTest {

        @Test
        @DisplayName("成功获取所有定时任务")
        void shouldReturnAllScheduledJobs() {
            Map<String, ScheduleJobInfo> jobs = new HashMap<>();
            jobs.put("testJob", createScheduleJobInfo("testJob", true));
            when(scheduleManagementService.getAllScheduledJobs()).thenReturn(jobs);

            ApiResponse<Map<String, ScheduleJobInfo>> response = controller.getScheduledJobs();

            assertTrue(response.isSuccess());
            assertTrue(response.getData().containsKey("testJob"));
        }

        @Test
        @DisplayName("获取定时任务时发生异常应返回失败")
        void shouldReturnFailureWhenExceptionOccurs() {
            when(scheduleManagementService.getAllScheduledJobs())
                    .thenThrow(new RuntimeException("测试异常"));

            ApiResponse<Map<String, ScheduleJobInfo>> response = controller.getScheduledJobs();

            assertFalse(response.isSuccess());
            assertTrue(response.getMessage().contains("失败"));
        }
    }

    @Nested
    @DisplayName("getEnabledScheduledJobs 测试")
    class GetEnabledScheduledJobsTest {

        @Test
        @DisplayName("成功获取启用的定时任务")
        void shouldReturnEnabledJobs() {
            Map<String, ScheduleJobInfo> jobs = new HashMap<>();
            jobs.put("enabledJob", createScheduleJobInfo("enabledJob", true));
            when(scheduleManagementService.getEnabledScheduledJobs()).thenReturn(jobs);

            ApiResponse<Map<String, ScheduleJobInfo>> response = controller.getEnabledScheduledJobs();

            assertTrue(response.isSuccess());
            assertTrue(response.getData().containsKey("enabledJob"));
        }

        @Test
        @DisplayName("获取启用任务时发生异常应返回失败")
        void shouldReturnFailureWhenExceptionOccurs() {
            when(scheduleManagementService.getEnabledScheduledJobs())
                    .thenThrow(new RuntimeException("测试异常"));

            ApiResponse<Map<String, ScheduleJobInfo>> response = controller.getEnabledScheduledJobs();

            assertFalse(response.isSuccess());
        }
    }

    @Nested
    @DisplayName("getJobScheduleInfo 测试")
    class GetJobScheduleInfoTest {

        @Test
        @DisplayName("成功获取指定任务的定时配置")
        void shouldReturnJobInfo() {
            ScheduleJobInfo jobInfo = createScheduleJobInfo("testJob", true);
            when(scheduleManagementService.getJobScheduleInfo("testJob"))
                    .thenReturn(Optional.of(jobInfo));

            ApiResponse<ScheduleJobInfo> response = controller.getJobScheduleInfo("testJob");

            assertTrue(response.isSuccess());
            assertEquals("testJob", response.getData().getJobName());
        }

        @Test
        @DisplayName("任务不存在应返回失败")
        void shouldReturnFailureWhenJobNotExists() {
            when(scheduleManagementService.getJobScheduleInfo("nonExistent"))
                    .thenReturn(Optional.empty());

            ApiResponse<ScheduleJobInfo> response = controller.getJobScheduleInfo("nonExistent");

            assertFalse(response.isSuccess());
            assertTrue(response.getMessage().contains("不存在"));
        }

        @Test
        @DisplayName("空任务名称应返回失败")
        void shouldReturnFailureWhenJobNameEmpty() {
            ApiResponse<ScheduleJobInfo> response = controller.getJobScheduleInfo("");

            assertFalse(response.isSuccess());
            assertTrue(response.getMessage().contains("不能为空"));
        }

        @Test
        @DisplayName("获取任务配置时发生异常应返回失败")
        void shouldReturnFailureWhenExceptionOccurs() {
            when(scheduleManagementService.getJobScheduleInfo(anyString()))
                    .thenThrow(new RuntimeException("测试异常"));

            ApiResponse<ScheduleJobInfo> response = controller.getJobScheduleInfo("testJob");

            assertFalse(response.isSuccess());
        }
    }

    @Nested
    @DisplayName("getScheduleStats 测试")
    class GetScheduleStatsTest {

        @Test
        @DisplayName("成功获取定时任务统计信息")
        void shouldReturnStats() {
            ScheduleStatsResponse stats = new ScheduleStatsResponse(5, 3, "2024-01-01 12:00:00");
            when(scheduleManagementService.getScheduleStats()).thenReturn(stats);

            ApiResponse<ScheduleStatsResponse> response = controller.getScheduleStats();

            assertTrue(response.isSuccess());
            assertEquals(5, response.getData().getTotalJobs());
            assertEquals(3, response.getData().getScheduledJobs());
        }

        @Test
        @DisplayName("获取统计信息时发生异常应返回失败")
        void shouldReturnFailureWhenExceptionOccurs() {
            when(scheduleManagementService.getScheduleStats())
                    .thenThrow(new RuntimeException("测试异常"));

            ApiResponse<ScheduleStatsResponse> response = controller.getScheduleStats();

            assertFalse(response.isSuccess());
        }
    }

    @Nested
    @DisplayName("refreshScheduleInfo 测试")
    class RefreshScheduleInfoTest {

        @Test
        @DisplayName("成功刷新定时任务信息")
        void shouldRefreshSuccessfully() {
            doNothing().when(scheduleManagementService).refreshScheduleInfo();

            ApiResponse<String> response = controller.refreshScheduleInfo();

            assertTrue(response.isSuccess());
            assertTrue(response.getMessage().contains("刷新"));
        }

        @Test
        @DisplayName("刷新时发生异常应返回失败")
        void shouldReturnFailureWhenExceptionOccurs() {
            doThrow(new RuntimeException("测试异常"))
                    .when(scheduleManagementService).refreshScheduleInfo();

            ApiResponse<String> response = controller.refreshScheduleInfo();

            assertFalse(response.isSuccess());
        }
    }

    private ScheduleJobInfo createScheduleJobInfo(String jobName, boolean enabled) {
        ScheduleJobInfo info = new ScheduleJobInfo(jobName, enabled, "Test job description");
        if (enabled) {
            info.setCronExpression("0 0 12 * * ?");
            info.setTimeZone("Asia/Shanghai");
            info.setNextExecutionTime("2024-01-01 12:00:00 CST");
        }
        return info;
    }
}
