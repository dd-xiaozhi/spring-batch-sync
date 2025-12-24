package com.aoaojiao.service;

import com.aoaojiao.batch.lock.ConcurrencyMode;
import com.aoaojiao.batch.lock.JobLockStrategy;
import com.aoaojiao.batch.template.AbstractBatchJob;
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
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.context.ApplicationContext;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * JobExecutionService 单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JobExecutionService 测试")
class JobExecutionServiceTest {

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private JobLauncher jobLauncher;

    @Mock
    private Map<String, Job> batchJobs;

    @Mock
    private JobLockStrategy jobLockStrategy;

    @InjectMocks
    private JobExecutionService jobExecutionService;

    @Mock
    private Job mockJob;

    @Mock
    private JobExecution mockJobExecution;

    @Mock
    private AbstractBatchJob<?, ?> mockBatchJob;

    @BeforeEach
    void setUp() {
        lenient().when(mockJobExecution.getId()).thenReturn(1L);
        lenient().when(mockJobExecution.getStatus()).thenReturn(BatchStatus.STARTED);
        lenient().when(mockJobExecution.getStartTime()).thenReturn(LocalDateTime.now());
    }

    @Nested
    @DisplayName("executeJob 测试 - ALLOW_MULTIPLE 模式")
    class ExecuteJobAllowMultipleTest {

        @Test
        @DisplayName("任务不存在应返回失败")
        void shouldFailWhenJobNotExists() {
            when(batchJobs.get("nonExistent")).thenReturn(null);

            JobExecutionService.ExecutionResult result = 
                jobExecutionService.executeJob("nonExistent", null, "api");

            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("不存在"));
        }

        @Test
        @DisplayName("ALLOW_MULTIPLE 模式应直接执行不检查锁")
        void shouldExecuteWithoutLockCheck() throws Exception {
            when(batchJobs.get("testJob")).thenReturn(mockJob);
            when(applicationContext.getBeansOfType(AbstractBatchJob.class)).thenReturn(new HashMap<>());
            when(jobLauncher.run(eq(mockJob), any(JobParameters.class))).thenReturn(mockJobExecution);

            JobExecutionService.ExecutionResult result = 
                jobExecutionService.executeJob("testJob", null, "api");

            assertTrue(result.isSuccess());
            verify(jobLockStrategy, never()).tryLock(anyString(), anyString(), anyLong());
        }
    }

    @Nested
    @DisplayName("executeJob 测试 - SINGLE_INSTANCE_REJECT 模式")
    class ExecuteJobSingleInstanceRejectTest {

        @BeforeEach
        void setUp() {
            when(mockBatchJob.getJobName()).thenReturn("testJob");
            when(mockBatchJob.getConcurrencyMode()).thenReturn(ConcurrencyMode.SINGLE_INSTANCE_REJECT);
            when(mockBatchJob.getLockTimeoutMs()).thenReturn(3600000L);
            
            Map<String, AbstractBatchJob> batchJobBeans = new HashMap<>();
            batchJobBeans.put("testBatchJob", mockBatchJob);
            lenient().when(applicationContext.getBeansOfType(AbstractBatchJob.class)).thenReturn(batchJobBeans);
        }

        @Test
        @DisplayName("获取锁成功应执行任务")
        void shouldExecuteWhenLockAcquired() throws Exception {
            when(batchJobs.get("testJob")).thenReturn(mockJob);
            when(jobLockStrategy.tryLock(eq("testJob"), anyString(), eq(3600000L))).thenReturn(true);
            when(jobLauncher.run(eq(mockJob), any(JobParameters.class))).thenReturn(mockJobExecution);

            JobExecutionService.ExecutionResult result = 
                jobExecutionService.executeJob("testJob", null, "api");

            assertTrue(result.isSuccess());
            assertNotNull(result.getExecutionId());
        }

        @Test
        @DisplayName("获取锁失败应返回被拒绝")
        void shouldRejectWhenLockNotAcquired() {
            when(batchJobs.get("testJob")).thenReturn(mockJob);
            when(jobLockStrategy.tryLock(eq("testJob"), anyString(), eq(3600000L))).thenReturn(false);
            when(jobLockStrategy.getLockHolder("testJob")).thenReturn("existing-exec-id");

            JobExecutionService.ExecutionResult result = 
                jobExecutionService.executeJob("testJob", null, "api");

            assertFalse(result.isSuccess());
            assertTrue(result.isRejected());
            assertTrue(result.getMessage().contains("正在执行中"));
        }
    }

    @Nested
    @DisplayName("releaseJobLock 测试")
    class ReleaseJobLockTest {

        @Test
        @DisplayName("应调用锁策略释放锁")
        void shouldCallUnlock() {
            jobExecutionService.releaseJobLock("testJob", "exec-1");
            verify(jobLockStrategy).unlock("testJob", "exec-1");
        }

        @Test
        @DisplayName("executionId 为 null 时不应调用释放")
        void shouldNotCallUnlockWhenExecutionIdNull() {
            jobExecutionService.releaseJobLock("testJob", null);
            verify(jobLockStrategy, never()).unlock(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("isJobLocked 测试")
    class IsJobLockedTest {

        @Test
        @DisplayName("应委托给锁策略")
        void shouldDelegateToLockStrategy() {
            when(jobLockStrategy.isLocked("testJob")).thenReturn(true);
            assertTrue(jobExecutionService.isJobLocked("testJob"));
            verify(jobLockStrategy).isLocked("testJob");
        }
    }

    @Nested
    @DisplayName("getJobLockHolder 测试")
    class GetJobLockHolderTest {

        @Test
        @DisplayName("应委托给锁策略")
        void shouldDelegateToLockStrategy() {
            when(jobLockStrategy.getLockHolder("testJob")).thenReturn("exec-1");
            assertEquals("exec-1", jobExecutionService.getJobLockHolder("testJob"));
            verify(jobLockStrategy).getLockHolder("testJob");
        }
    }

    @Nested
    @DisplayName("forceUnlockJob 测试")
    class ForceUnlockJobTest {

        @Test
        @DisplayName("应委托给锁策略")
        void shouldDelegateToLockStrategy() {
            when(jobLockStrategy.forceUnlock("testJob")).thenReturn(true);
            assertTrue(jobExecutionService.forceUnlockJob("testJob"));
            verify(jobLockStrategy).forceUnlock("testJob");
        }
    }

    @Nested
    @DisplayName("ExecutionResult 测试")
    class ExecutionResultTest {

        @Test
        @DisplayName("success 应正确创建")
        void successShouldCreateCorrectly() {
            JobExecutionService.ExecutionResult result = 
                JobExecutionService.ExecutionResult.success("成功", mockJobExecution, "exec-1");

            assertTrue(result.isSuccess());
            assertFalse(result.isRejected());
            assertEquals("成功", result.getMessage());
            assertEquals(mockJobExecution, result.getJobExecution());
            assertEquals("exec-1", result.getExecutionId());
        }

        @Test
        @DisplayName("failure 应正确创建")
        void failureShouldCreateCorrectly() {
            JobExecutionService.ExecutionResult result = 
                JobExecutionService.ExecutionResult.failure("失败");

            assertFalse(result.isSuccess());
            assertFalse(result.isRejected());
            assertEquals("失败", result.getMessage());
            assertNull(result.getJobExecution());
        }

        @Test
        @DisplayName("rejected 应正确创建")
        void rejectedShouldCreateCorrectly() {
            JobExecutionService.ExecutionResult result = 
                JobExecutionService.ExecutionResult.rejected("被拒绝");

            assertFalse(result.isSuccess());
            assertTrue(result.isRejected());
            assertEquals("被拒绝", result.getMessage());
        }
    }
}
