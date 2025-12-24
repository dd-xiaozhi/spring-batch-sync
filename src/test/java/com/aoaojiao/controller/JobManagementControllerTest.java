package com.aoaojiao.controller;

import com.aoaojiao.model.dto.ApiResponse;
import com.aoaojiao.model.dto.JobExecutionResponse;
import com.aoaojiao.model.dto.JobStopResponse;
import com.aoaojiao.model.dto.JobStatusResponse;
import com.aoaojiao.model.dto.RunningJobsResponse;
import com.aoaojiao.model.dto.StopAllJobsResponse;
import com.aoaojiao.service.JobExecutionService;
import com.aoaojiao.service.JobManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.BatchStatus;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * JobManagementController 单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JobManagementController 测试")
class JobManagementControllerTest {

    @Mock
    private JobManagementService jobManagementService;

    @Mock
    private JobExecutionService jobExecutionService;

    @Mock
    private Map<String, Job> batchJobs;

    @InjectMocks
    private JobManagementController controller;

    private JobExecution mockJobExecution;

    @BeforeEach
    void setUp() {
        mockJobExecution = mock(JobExecution.class);
        lenient().when(mockJobExecution.getId()).thenReturn(1L);
        lenient().when(mockJobExecution.getStatus()).thenReturn(BatchStatus.STARTED);
        lenient().when(mockJobExecution.getStartTime()).thenReturn(LocalDateTime.now());
    }

    @Nested
    @DisplayName("getAllJobs 测试")
    class GetAllJobsTest {

        @Test
        @DisplayName("成功获取所有任务列表")
        void shouldReturnAllJobs() {
            Job mockJob = mock(Job.class);
            when(mockJob.getName()).thenReturn("testJob");
            Map<String, Job> jobs = new HashMap<>();
            jobs.put("testJob", mockJob);
            when(batchJobs.entrySet()).thenReturn(jobs.entrySet());

            ApiResponse<Map<String, String>> response = controller.getAllJobs();

            assertTrue(response.isSuccess());
            assertEquals("获取任务列表成功", response.getMessage());
        }
    }

    @Nested
    @DisplayName("startJob 测试")
    class StartJobTest {

        @Test
        @DisplayName("成功启动任务")
        void shouldStartJobSuccessfully() {
            JobManagementService.JobExecutionResult result = 
                    JobManagementService.JobExecutionResult.success("任务启动成功", mockJobExecution, "exec-1");
            when(jobManagementService.startJob(eq("testJob"), any())).thenReturn(result);

            ApiResponse<JobExecutionResponse> response = controller.startJob("testJob", null);

            assertTrue(response.isSuccess());
            assertEquals("任务启动成功", response.getMessage());
            assertNotNull(response.getData());
        }

        @Test
        @DisplayName("启动不存在的任务应返回失败")
        void shouldReturnFailureWhenJobNotExists() {
            JobManagementService.JobExecutionResult result = 
                    JobManagementService.JobExecutionResult.failure("任务不存在");
            when(jobManagementService.startJob(eq("nonExistent"), any())).thenReturn(result);

            ApiResponse<JobExecutionResponse> response = controller.startJob("nonExistent", null);

            assertFalse(response.isSuccess());
        }

        @Test
        @DisplayName("任务被拒绝时应返回rejected响应")
        void shouldReturnRejectedWhenJobRejected() {
            JobManagementService.JobExecutionResult result = 
                    JobManagementService.JobExecutionResult.rejected("任务正在执行中");
            when(jobManagementService.startJob(eq("testJob"), any())).thenReturn(result);

            ApiResponse<JobExecutionResponse> response = controller.startJob("testJob", null);

            assertFalse(response.isSuccess());
            assertEquals("JOB_REJECTED", response.getErrorCode());
        }

        @Test
        @DisplayName("启动任务时传递自定义参数")
        void shouldStartJobWithCustomParameters() {
            JobManagementService.JobExecutionResult result = 
                    JobManagementService.JobExecutionResult.success("任务启动成功", mockJobExecution, "exec-1");
            when(jobManagementService.startJob(eq("testJob"), any())).thenReturn(result);

            Map<String, String> params = new HashMap<>();
            params.put("param1", "value1");

            ApiResponse<JobExecutionResponse> response = controller.startJob("testJob", params);

            assertTrue(response.isSuccess());
            verify(jobManagementService).startJob(eq("testJob"), eq(params));
        }
    }

    @Nested
    @DisplayName("stopJob 测试")
    class StopJobTest {

        @Test
        @DisplayName("成功停止任务")
        void shouldStopJobSuccessfully() {
            JobManagementService.JobStopResult result = 
                    JobManagementService.JobStopResult.success("任务停止成功", 
                            Arrays.asList(1L, 2L), Collections.emptyList());
            when(jobManagementService.stopJob("testJob")).thenReturn(result);

            ApiResponse<JobStopResponse> response = controller.stopJob("testJob");

            assertTrue(response.isSuccess());
            assertNotNull(response.getData());
            assertEquals(2, response.getData().getStoppedExecutions().size());
        }

        @Test
        @DisplayName("停止没有运行实例的任务应返回失败")
        void shouldReturnFailureWhenNoRunningInstances() {
            JobManagementService.JobStopResult result = 
                    JobManagementService.JobStopResult.failure("没有正在运行的实例");
            when(jobManagementService.stopJob("testJob")).thenReturn(result);

            ApiResponse<JobStopResponse> response = controller.stopJob("testJob");

            assertFalse(response.isSuccess());
        }
    }

    @Nested
    @DisplayName("stopJobExecution 测试")
    class StopJobExecutionTest {

        @Test
        @DisplayName("成功停止指定执行")
        void shouldStopExecutionSuccessfully() {
            JobManagementService.JobStopResult result = 
                    JobManagementService.JobStopResult.success("执行停止成功", 
                            Collections.singletonList(1L), Collections.emptyList());
            when(jobManagementService.stopJobExecution(1L)).thenReturn(result);

            ApiResponse<JobStopResponse> response = controller.stopJobExecution(1L);

            assertTrue(response.isSuccess());
        }

        @Test
        @DisplayName("停止不存在的执行应返回失败")
        void shouldReturnFailureWhenExecutionNotExists() {
            JobManagementService.JobStopResult result = 
                    JobManagementService.JobStopResult.failure("执行不存在");
            when(jobManagementService.stopJobExecution(999L)).thenReturn(result);

            ApiResponse<JobStopResponse> response = controller.stopJobExecution(999L);

            assertFalse(response.isSuccess());
        }
    }

    @Nested
    @DisplayName("getJobStatus 测试")
    class GetJobStatusTest {

        @Test
        @DisplayName("成功获取任务状态")
        void shouldReturnJobStatus() {
            JobManagementService.JobStatusInfo statusInfo = 
                    JobManagementService.JobStatusInfo.success("testJob", 
                            Collections.singleton(1L), Collections.emptyList());
            when(jobManagementService.getJobStatus("testJob")).thenReturn(statusInfo);

            ApiResponse<JobStatusResponse> response = controller.getJobStatus("testJob");

            assertTrue(response.isSuccess());
            assertEquals("testJob", response.getData().getJobName());
        }

        @Test
        @DisplayName("获取不存在任务的状态应返回失败")
        void shouldReturnFailureWhenJobNotExists() {
            JobManagementService.JobStatusInfo statusInfo = 
                    JobManagementService.JobStatusInfo.notFound("任务不存在");
            when(jobManagementService.getJobStatus("nonExistent")).thenReturn(statusInfo);

            ApiResponse<JobStatusResponse> response = controller.getJobStatus("nonExistent");

            assertFalse(response.isSuccess());
        }
    }

    @Nested
    @DisplayName("getRunningJobs 测试")
    class GetRunningJobsTest {

        @Test
        @DisplayName("成功获取正在运行的任务")
        void shouldReturnRunningJobs() {
            Map<String, Set<Long>> runningJobs = new HashMap<>();
            runningJobs.put("job1", Collections.singleton(1L));
            when(jobManagementService.getRunningJobs()).thenReturn(runningJobs);

            ApiResponse<RunningJobsResponse> response = controller.getRunningJobs();

            assertTrue(response.isSuccess());
            assertEquals(1, response.getData().getTotalRunningJobs());
        }

        @Test
        @DisplayName("没有运行任务时返回空列表")
        void shouldReturnEmptyWhenNoRunningJobs() {
            when(jobManagementService.getRunningJobs()).thenReturn(Collections.emptyMap());

            ApiResponse<RunningJobsResponse> response = controller.getRunningJobs();

            assertTrue(response.isSuccess());
            assertEquals(0, response.getData().getTotalRunningJobs());
        }
    }

    @Nested
    @DisplayName("stopAllJobs 测试")
    class StopAllJobsTest {

        @Test
        @DisplayName("成功停止所有任务")
        void shouldStopAllJobsSuccessfully() {
            Map<String, Object> result = new HashMap<>();
            Map<String, List<Long>> stoppedJobs = new HashMap<>();
            stoppedJobs.put("job1", Arrays.asList(1L, 2L));
            result.put("stoppedJobs", stoppedJobs);
            result.put("errors", Collections.emptyList());
            when(jobManagementService.forceStopAllJobs()).thenReturn(result);

            ApiResponse<StopAllJobsResponse> response = controller.stopAllJobs();

            assertTrue(response.isSuccess());
        }
    }

    @Nested
    @DisplayName("getJobHistory 测试")
    class GetJobHistoryTest {

        @Test
        @DisplayName("成功获取任务执行历史")
        void shouldReturnJobHistory() {
            JobManagementService.JobStatusInfo statusInfo = 
                    JobManagementService.JobStatusInfo.success("testJob", 
                            Collections.emptySet(), Collections.emptyList());
            when(jobManagementService.getJobStatus("testJob")).thenReturn(statusInfo);

            ApiResponse<JobStatusResponse> response = controller.getJobHistory("testJob");

            assertTrue(response.isSuccess());
            assertEquals("testJob", response.getData().getJobName());
        }
    }

    @Nested
    @DisplayName("getJobLockStatus 测试")
    class GetJobLockStatusTest {

        @Test
        @DisplayName("成功获取任务锁状态 - 已锁定")
        void shouldReturnLockedStatus() {
            when(jobExecutionService.isJobLocked("testJob")).thenReturn(true);
            when(jobExecutionService.getJobLockHolder("testJob")).thenReturn("exec-1");

            ApiResponse<Map<String, Object>> response = controller.getJobLockStatus("testJob");

            assertTrue(response.isSuccess());
            assertEquals("testJob", response.getData().get("jobName"));
            assertEquals(true, response.getData().get("isLocked"));
            assertEquals("exec-1", response.getData().get("lockHolder"));
        }

        @Test
        @DisplayName("成功获取任务锁状态 - 未锁定")
        void shouldReturnUnlockedStatus() {
            when(jobExecutionService.isJobLocked("testJob")).thenReturn(false);
            when(jobExecutionService.getJobLockHolder("testJob")).thenReturn(null);

            ApiResponse<Map<String, Object>> response = controller.getJobLockStatus("testJob");

            assertTrue(response.isSuccess());
            assertEquals(false, response.getData().get("isLocked"));
            assertEquals("", response.getData().get("lockHolder"));
        }
    }

    @Nested
    @DisplayName("forceReleaseLock 测试")
    class ForceReleaseLockTest {

        @Test
        @DisplayName("成功释放任务锁")
        void shouldReleaseLockSuccessfully() {
            when(jobExecutionService.forceUnlockJob("testJob")).thenReturn(true);

            ApiResponse<String> response = controller.forceReleaseLock("testJob");

            assertTrue(response.isSuccess());
            assertEquals("任务锁已释放", response.getMessage());
        }

        @Test
        @DisplayName("释放不存在的锁应返回失败")
        void shouldReturnFailureWhenLockNotExists() {
            when(jobExecutionService.forceUnlockJob("testJob")).thenReturn(false);

            ApiResponse<String> response = controller.forceReleaseLock("testJob");

            assertFalse(response.isSuccess());
        }
    }
}
