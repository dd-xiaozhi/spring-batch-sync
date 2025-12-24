package com.aoaojiao.model.dto;

import com.aoaojiao.service.JobManagementService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JobStatusResponse 单元测试
 */
@DisplayName("JobStatusResponse 测试")
class JobStatusResponseTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            JobStatusResponse response = new JobStatusResponse();
            assertNull(response.getJobName());
            assertNull(response.getIsRunning());
            assertNull(response.getRunningExecutions());
            assertNull(response.getRunningCount());
            assertNull(response.getRecentExecutions());
        }

        @Test
        @DisplayName("四参数构造函数应正确计算运行数量")
        void shouldCalculateRunningCount() {
            Set<Long> running = new HashSet<>(Arrays.asList(1L, 2L, 3L));
            List<JobManagementService.JobExecutionInfo> executions = Collections.emptyList();
            
            JobStatusResponse response = new JobStatusResponse("testJob", true, running, executions);
            
            assertEquals("testJob", response.getJobName());
            assertTrue(response.getIsRunning());
            assertEquals(3, response.getRunningCount());
            assertEquals(running, response.getRunningExecutions());
            assertEquals(executions, response.getRecentExecutions());
        }

        @Test
        @DisplayName("空运行集合应返回0运行数量")
        void shouldReturnZeroForEmptySet() {
            JobStatusResponse response = new JobStatusResponse("testJob", false, 
                    Collections.emptySet(), Collections.emptyList());
            assertEquals(0, response.getRunningCount());
        }

        @Test
        @DisplayName("null运行集合应返回0运行数量")
        void shouldReturnZeroForNullSet() {
            JobStatusResponse response = new JobStatusResponse("testJob", false, 
                    null, Collections.emptyList());
            assertEquals(0, response.getRunningCount());
        }
    }

    @Nested
    @DisplayName("Setter测试")
    class SetterTest {

        @Test
        @DisplayName("setJobName应正确设置值")
        void setJobNameShouldWork() {
            JobStatusResponse response = new JobStatusResponse();
            response.setJobName("newJob");
            assertEquals("newJob", response.getJobName());
        }

        @Test
        @DisplayName("setIsRunning应正确设置值")
        void setIsRunningShouldWork() {
            JobStatusResponse response = new JobStatusResponse();
            response.setIsRunning(true);
            assertTrue(response.getIsRunning());
        }

        @Test
        @DisplayName("setRunningExecutions应重新计算运行数量")
        void setRunningExecutionsShouldRecalculateCount() {
            JobStatusResponse response = new JobStatusResponse();
            response.setRunningExecutions(new HashSet<>(Arrays.asList(1L, 2L)));
            assertEquals(2, response.getRunningCount());
        }

        @Test
        @DisplayName("setRunningExecutions设置null应返回0")
        void setRunningExecutionsNullShouldReturnZero() {
            JobStatusResponse response = new JobStatusResponse();
            response.setRunningExecutions(null);
            assertEquals(0, response.getRunningCount());
        }

        @Test
        @DisplayName("setRunningCount应直接设置值")
        void setRunningCountShouldSetDirectly() {
            JobStatusResponse response = new JobStatusResponse();
            response.setRunningCount(10);
            assertEquals(10, response.getRunningCount());
        }

        @Test
        @DisplayName("setRecentExecutions应正确设置值")
        void setRecentExecutionsShouldWork() {
            JobStatusResponse response = new JobStatusResponse();
            List<JobManagementService.JobExecutionInfo> executions = Collections.emptyList();
            response.setRecentExecutions(executions);
            assertEquals(executions, response.getRecentExecutions());
        }
    }
}
