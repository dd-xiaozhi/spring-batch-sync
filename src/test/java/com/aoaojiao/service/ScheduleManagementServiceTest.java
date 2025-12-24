package com.aoaojiao.service;

import com.aoaojiao.batch.template.AbstractBatchJob;
import com.aoaojiao.model.dto.ScheduleStatsResponse;
import com.aoaojiao.model.entity.ScheduleJobInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.context.ApplicationContext;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ScheduleManagementService 单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ScheduleManagementService 测试")
class ScheduleManagementServiceTest {

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private CronExpressionService cronExpressionService;

    @Mock
    private BatchScheduleService batchScheduleService;

    @InjectMocks
    private ScheduleManagementService scheduleManagementService;

    private Map<String, AbstractBatchJob> mockBatchJobs;
    private TestBatchJob enabledJob;
    private TestBatchJob disabledJob;

    @BeforeEach
    void setUp() {
        mockBatchJobs = new HashMap<>();
        enabledJob = new TestBatchJob("enabledJob", true, "0 0 12 * * ?", "Asia/Shanghai");
        disabledJob = new TestBatchJob("disabledJob", false, null, null);
        mockBatchJobs.put("enabledJob", enabledJob);
        mockBatchJobs.put("disabledJob", disabledJob);
    }

    @Nested
    @DisplayName("getAllScheduledJobs 测试")
    class GetAllScheduledJobsTest {

        @Test
        @DisplayName("应返回所有任务的配置信息")
        void shouldReturnAllJobs() {
            when(applicationContext.getBeansOfType(AbstractBatchJob.class)).thenReturn(mockBatchJobs);
            when(cronExpressionService.getNextExecutionTime(anyString(), anyString()))
                    .thenReturn("2024-01-01 12:00:00 CST");

            Map<String, ScheduleJobInfo> result = scheduleManagementService.getAllScheduledJobs();

            assertEquals(2, result.size());
            assertTrue(result.containsKey("enabledJob"));
            assertTrue(result.containsKey("disabledJob"));
        }

        @Test
        @DisplayName("空任务列表应返回空Map")
        void shouldReturnEmptyMapWhenNoJobs() {
            when(applicationContext.getBeansOfType(AbstractBatchJob.class)).thenReturn(new HashMap<>());

            Map<String, ScheduleJobInfo> result = scheduleManagementService.getAllScheduledJobs();

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getEnabledScheduledJobs 测试")
    class GetEnabledScheduledJobsTest {

        @Test
        @DisplayName("应只返回启用定时任务的任务")
        void shouldReturnOnlyEnabledJobs() {
            when(applicationContext.getBeansOfType(AbstractBatchJob.class)).thenReturn(mockBatchJobs);
            when(cronExpressionService.getNextExecutionTime(anyString(), anyString()))
                    .thenReturn("2024-01-01 12:00:00 CST");

            Map<String, ScheduleJobInfo> result = scheduleManagementService.getEnabledScheduledJobs();

            assertEquals(1, result.size());
            assertTrue(result.containsKey("enabledJob"));
            assertFalse(result.containsKey("disabledJob"));
        }
    }

    @Nested
    @DisplayName("getJobScheduleInfo 测试")
    class GetJobScheduleInfoTest {

        @Test
        @DisplayName("存在的任务应返回Optional包装的信息")
        void shouldReturnJobInfoWhenExists() {
            when(applicationContext.getBeansOfType(AbstractBatchJob.class)).thenReturn(mockBatchJobs);
            when(cronExpressionService.getNextExecutionTime(anyString(), anyString()))
                    .thenReturn("2024-01-01 12:00:00 CST");

            Optional<ScheduleJobInfo> result = scheduleManagementService.getJobScheduleInfo("enabledJob");

            assertTrue(result.isPresent());
            assertEquals("enabledJob", result.get().getJobName());
        }

        @Test
        @DisplayName("不存在的任务应返回空Optional")
        void shouldReturnEmptyWhenJobNotExists() {
            when(applicationContext.getBeansOfType(AbstractBatchJob.class)).thenReturn(mockBatchJobs);

            Optional<ScheduleJobInfo> result = scheduleManagementService.getJobScheduleInfo("nonExistentJob");

            assertFalse(result.isPresent());
        }
    }

    @Nested
    @DisplayName("getScheduleStats 测试")
    class GetScheduleStatsTest {

        @Test
        @DisplayName("应返回正确的统计信息")
        void shouldReturnCorrectStats() {
            when(applicationContext.getBeansOfType(AbstractBatchJob.class)).thenReturn(mockBatchJobs);

            ScheduleStatsResponse stats = scheduleManagementService.getScheduleStats();

            assertEquals(2, stats.getTotalJobs());
            assertEquals(1, stats.getScheduledJobs());
            assertEquals(1, stats.getUnscheduledJobs());
            assertNotNull(stats.getCurrentTime());
        }
    }

    @Nested
    @DisplayName("refreshScheduleInfo 测试")
    class RefreshScheduleInfoTest {

        @Test
        @DisplayName("应调用BatchScheduleService的printScheduledJobs方法")
        void shouldCallPrintScheduledJobs() {
            scheduleManagementService.refreshScheduleInfo();

            verify(batchScheduleService, times(1)).printScheduledJobs();
        }
    }

    /**
     * 测试用的BatchJob实现
     */
    private static class TestBatchJob implements AbstractBatchJob<String, String> {
        private final String jobName;
        private final boolean scheduleEnabled;
        private final String scheduleCron;
        private final String scheduleZone;

        TestBatchJob(String jobName, boolean scheduleEnabled, String scheduleCron, String scheduleZone) {
            this.jobName = jobName;
            this.scheduleEnabled = scheduleEnabled;
            this.scheduleCron = scheduleCron;
            this.scheduleZone = scheduleZone;
        }

        @Override
        public String getJobName() { return jobName; }

        @Override
        public boolean isScheduleEnabled() { return scheduleEnabled; }

        @Override
        public String getScheduleCron() { return scheduleCron; }

        @Override
        public String getScheduleZone() { return scheduleZone != null ? scheduleZone : "UTC"; }

        @Override
        public ItemReader<String> createItemReader() { return null; }

        @Override
        public ItemProcessor<String, String> createItemProcessor() { return null; }

        @Override
        public ItemWriter<String> createItemWriter() { return null; }
    }
}
