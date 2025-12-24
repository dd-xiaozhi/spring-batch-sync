package com.aoaojiao.service;

import com.aoaojiao.batch.lock.JobLockStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.NoSuchJobExecutionException;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * JobManagementService 单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JobManagementService 测试")
class JobManagementServiceTest {

    @Mock
    private JobLauncher jobLauncher;

    @Mock
    private JobOperator jobOperator;

    @Mock
    private JobExplorer jobExplorer;

    @Mock
    private Map<String, Job> batchJobs;

    @Mock
    private JobExecutionService jobExecutionService;

    @Mock
    private JobLockStrategy jobLockStrategy;

    @InjectMocks
    private JobManagementService jobManagementService;

    @Mock
    private Job mockJob;

    @Mock
    private JobExecution mockJobExecution;

    @BeforeEach
    void setUp() {
        lenient().when(mockJobExecution.getId()).thenReturn(1L);
        lenient().when(mockJobExecution.getStatus()).thenReturn(BatchStatus.STARTED);
        lenient().when(mockJobExecution.getStartTime()).thenReturn(LocalDateTime.now());
        lenient().when(mockJobExecution.getExitStatus()).thenReturn(ExitStatus.EXECUTING);
    }

    @Nested
    @DisplayName("startJob 测试")
    class StartJobTest {

        @Test
        @DisplayName("启动存在的任务应成功")
        void shouldStartJobSuccessfully() throws Exception {
            JobExecutionService.ExecutionResult execResult = 
                JobExecutionService.ExecutionResult.success("任务启动成功", mockJobExecution, "exec-1");
            when(jobExecutionService.executeJob(eq("testJob"), any(), eq("api"))).thenReturn(execResult);

            JobManagementService.JobExecutionResult result = jobManagementService.startJob("testJob", null);

            assertTrue(result.isSuccess());
            assertEquals("任务启动成功", result.getMessage());
            assertNotNull(result.getJobExecution());
        }

        @Test
        @DisplayName("启动不存在的任务应失败")
        void shouldFailWhenJobNotExists() {
            JobExecutionService.ExecutionResult execResult = 
                JobExecutionService.ExecutionResult.failure("任务 nonExistentJob 不存在");
            when(jobExecutionService.executeJob(eq("nonExistentJob"), any(), eq("api"))).thenReturn(execResult);

            JobManagementService.JobExecutionResult result = jobManagementService.startJob("nonExistentJob", null);

            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("不存在"));
        }

        @Test
        @DisplayName("任务被拒绝时应返回rejected状态")
        void shouldReturnRejectedWhenJobRejected() {
            JobExecutionService.ExecutionResult execResult = 
                JobExecutionService.ExecutionResult.rejected("任务正在执行中");
            when(jobExecutionService.executeJob(eq("testJob"), any(), eq("api"))).thenReturn(execResult);

            JobManagementService.JobExecutionResult result = jobManagementService.startJob("testJob", null);

            assertFalse(result.isSuccess());
            assertTrue(result.isRejected());
        }

        @Test
        @DisplayName("启动任务时应包含自定义参数")
        void shouldIncludeCustomParameters() throws Exception {
            JobExecutionService.ExecutionResult execResult = 
                JobExecutionService.ExecutionResult.success("任务启动成功", mockJobExecution, "exec-1");
            when(jobExecutionService.executeJob(eq("testJob"), any(), eq("api"))).thenReturn(execResult);

            Map<String, String> params = new HashMap<>();
            params.put("customParam", "customValue");

            JobManagementService.JobExecutionResult result = jobManagementService.startJob("testJob", params);

            assertTrue(result.isSuccess());
            verify(jobExecutionService).executeJob(eq("testJob"), eq(params), eq("api"));
        }
    }

    @Nested
    @DisplayName("stopJob 测试")
    class StopJobTest {

        @Test
        @DisplayName("停止正在运行的任务应成功")
        void shouldStopRunningJobSuccessfully() throws Exception {
            Set<Long> runningExecutions = new HashSet<>(Arrays.asList(1L, 2L));
            when(jobOperator.getRunningExecutions("testJob")).thenReturn(runningExecutions);
            when(jobOperator.stop(anyLong())).thenReturn(true);

            JobManagementService.JobStopResult result = jobManagementService.stopJob("testJob");

            assertTrue(result.isSuccess());
            assertEquals(2, result.getStoppedExecutions().size());
        }

        @Test
        @DisplayName("停止没有运行实例的任务应失败")
        void shouldFailWhenNoRunningInstances() throws Exception {
            when(jobOperator.getRunningExecutions("testJob")).thenReturn(Collections.emptySet());

            JobManagementService.JobStopResult result = jobManagementService.stopJob("testJob");

            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("没有正在运行的实例"));
        }
    }

    @Nested
    @DisplayName("stopJobExecution 测试")
    class StopJobExecutionTest {

        @Test
        @DisplayName("停止存在且正在运行的执行应成功")
        void shouldStopRunningExecutionSuccessfully() throws Exception {
            when(jobExplorer.getJobExecution(1L)).thenReturn(mockJobExecution);
            when(mockJobExecution.getStatus()).thenReturn(BatchStatus.STARTED);
            when(jobOperator.stop(1L)).thenReturn(true);

            JobManagementService.JobStopResult result = jobManagementService.stopJobExecution(1L);

            assertTrue(result.isSuccess());
            assertTrue(result.getStoppedExecutions().contains(1L));
        }

        @Test
        @DisplayName("停止不存在的执行应失败")
        void shouldFailWhenExecutionNotExists() {
            when(jobExplorer.getJobExecution(999L)).thenReturn(null);

            JobManagementService.JobStopResult result = jobManagementService.stopJobExecution(999L);

            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("不存在"));
        }

        @Test
        @DisplayName("停止已完成的执行应失败")
        void shouldFailWhenExecutionNotRunning() {
            when(jobExplorer.getJobExecution(1L)).thenReturn(mockJobExecution);
            when(mockJobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);

            JobManagementService.JobStopResult result = jobManagementService.stopJobExecution(1L);

            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("无法停止"));
        }
    }

    @Nested
    @DisplayName("getJobStatus 测试")
    class GetJobStatusTest {

        @Test
        @DisplayName("获取存在任务的状态应成功")
        void shouldGetStatusSuccessfully() throws Exception {
            when(batchJobs.containsKey("testJob")).thenReturn(true);
            when(jobOperator.getRunningExecutions("testJob")).thenReturn(Collections.emptySet());
            when(jobExplorer.getJobInstances("testJob", 0, 10)).thenReturn(Collections.emptyList());

            JobManagementService.JobStatusInfo result = jobManagementService.getJobStatus("testJob");

            assertTrue(result.isSuccess());
            assertEquals("testJob", result.getJobName());
        }

        @Test
        @DisplayName("获取不存在任务的状态应失败")
        void shouldFailWhenJobNotExists() {
            when(batchJobs.containsKey("nonExistentJob")).thenReturn(false);

            JobManagementService.JobStatusInfo result = jobManagementService.getJobStatus("nonExistentJob");

            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("不存在"));
        }
    }

    @Nested
    @DisplayName("getRunningJobs 测试")
    class GetRunningJobsTest {

        @Test
        @DisplayName("应返回所有正在运行的任务")
        void shouldReturnAllRunningJobs() throws Exception {
            Set<String> jobNames = new HashSet<>(Arrays.asList("job1", "job2"));
            when(batchJobs.keySet()).thenReturn(jobNames);
            when(jobOperator.getRunningExecutions("job1")).thenReturn(Collections.singleton(1L));
            when(jobOperator.getRunningExecutions("job2")).thenReturn(Collections.emptySet());

            Map<String, Set<Long>> result = jobManagementService.getRunningJobs();

            assertEquals(1, result.size());
            assertTrue(result.containsKey("job1"));
        }
    }

    @Nested
    @DisplayName("forceStopAllJobs 测试")
    class ForceStopAllJobsTest {

        @Test
        @DisplayName("应停止所有正在运行的任务")
        void shouldStopAllRunningJobs() throws Exception {
            Set<String> jobNames = new HashSet<>(Arrays.asList("job1", "job2"));
            when(batchJobs.keySet()).thenReturn(jobNames);
            when(jobOperator.getRunningExecutions("job1")).thenReturn(Collections.singleton(1L));
            when(jobOperator.getRunningExecutions("job2")).thenReturn(Collections.emptySet());
            when(jobOperator.stop(1L)).thenReturn(true);

            Map<String, Object> result = jobManagementService.forceStopAllJobs();

            assertNotNull(result.get("stoppedJobs"));
            assertNotNull(result.get("errors"));
        }
    }

    @Nested
    @DisplayName("内部类测试")
    class InnerClassesTest {

        @Test
        @DisplayName("JobStartInfo应正确存储信息")
        void jobStartInfoShouldStoreCorrectly() {
            Map<String, String> params = new HashMap<>();
            params.put("key", "value");
            LocalDateTime startTime = LocalDateTime.now();

            JobManagementService.JobStartInfo info = new JobManagementService.JobStartInfo("testJob", startTime, params);

            assertEquals("testJob", info.getJobName());
            assertEquals(startTime, info.getStartTime());
            assertEquals(params, info.getParameters());
            assertNull(info.getLockExecutionId());
        }

        @Test
        @DisplayName("JobStartInfo应正确存储锁执行ID")
        void jobStartInfoShouldStoreLockExecutionId() {
            Map<String, String> params = new HashMap<>();
            LocalDateTime startTime = LocalDateTime.now();

            JobManagementService.JobStartInfo info = 
                new JobManagementService.JobStartInfo("testJob", startTime, params, "lock-exec-1");

            assertEquals("testJob", info.getJobName());
            assertEquals("lock-exec-1", info.getLockExecutionId());
        }

        @Test
        @DisplayName("JobExecutionResult成功应正确创建")
        void jobExecutionResultSuccessShouldCreateCorrectly() {
            JobManagementService.JobExecutionResult result = 
                    JobManagementService.JobExecutionResult.success("成功", mockJobExecution, "exec-1");

            assertTrue(result.isSuccess());
            assertFalse(result.isRejected());
            assertEquals("成功", result.getMessage());
            assertNotNull(result.getJobExecution());
            assertEquals("exec-1", result.getLockExecutionId());
        }

        @Test
        @DisplayName("JobExecutionResult失败应正确创建")
        void jobExecutionResultFailureShouldCreateCorrectly() {
            JobManagementService.JobExecutionResult result = 
                    JobManagementService.JobExecutionResult.failure("失败");

            assertFalse(result.isSuccess());
            assertFalse(result.isRejected());
            assertEquals("失败", result.getMessage());
            assertNull(result.getJobExecution());
        }

        @Test
        @DisplayName("JobExecutionResult被拒绝应正确创建")
        void jobExecutionResultRejectedShouldCreateCorrectly() {
            JobManagementService.JobExecutionResult result = 
                    JobManagementService.JobExecutionResult.rejected("任务正在执行中");

            assertFalse(result.isSuccess());
            assertTrue(result.isRejected());
            assertEquals("任务正在执行中", result.getMessage());
        }

        @Test
        @DisplayName("JobStopResult成功应正确创建")
        void jobStopResultSuccessShouldCreateCorrectly() {
            List<Long> stopped = Arrays.asList(1L, 2L);
            List<String> errors = Collections.emptyList();

            JobManagementService.JobStopResult result = 
                    JobManagementService.JobStopResult.success("成功", stopped, errors);

            assertTrue(result.isSuccess());
            assertEquals(2, result.getStoppedExecutions().size());
        }

        @Test
        @DisplayName("JobStatusInfo成功应正确创建")
        void jobStatusInfoSuccessShouldCreateCorrectly() {
            Set<Long> running = Collections.singleton(1L);
            List<JobManagementService.JobExecutionInfo> executions = Collections.emptyList();

            JobManagementService.JobStatusInfo info = 
                    JobManagementService.JobStatusInfo.success("testJob", running, executions);

            assertTrue(info.isSuccess());
            assertEquals("testJob", info.getJobName());
            assertTrue(info.isRunning());
        }
    }
}
