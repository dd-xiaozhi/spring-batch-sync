package com.aoaojiao.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RunningJobsResponse 单元测试
 */
@DisplayName("RunningJobsResponse 测试")
class RunningJobsResponseTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            RunningJobsResponse response = new RunningJobsResponse();
            assertNull(response.getRunningJobs());
            assertNull(response.getTotalRunningJobs());
        }

        @Test
        @DisplayName("单参数构造函数应正确计算运行任务数")
        void shouldCalculateTotalRunningJobs() {
            Map<String, Set<Long>> runningJobs = new HashMap<>();
            runningJobs.put("job1", new HashSet<>(Arrays.asList(1L, 2L)));
            runningJobs.put("job2", Collections.singleton(3L));
            
            RunningJobsResponse response = new RunningJobsResponse(runningJobs);
            
            assertEquals(2, response.getTotalRunningJobs());
            assertEquals(runningJobs, response.getRunningJobs());
        }

        @Test
        @DisplayName("空Map应返回0运行任务数")
        void shouldReturnZeroForEmptyMap() {
            RunningJobsResponse response = new RunningJobsResponse(Collections.emptyMap());
            assertEquals(0, response.getTotalRunningJobs());
        }

        @Test
        @DisplayName("null Map应返回0运行任务数")
        void shouldReturnZeroForNullMap() {
            RunningJobsResponse response = new RunningJobsResponse(null);
            assertEquals(0, response.getTotalRunningJobs());
        }
    }

    @Nested
    @DisplayName("Setter测试")
    class SetterTest {

        @Test
        @DisplayName("setRunningJobs应重新计算运行任务数")
        void setRunningJobsShouldRecalculateTotal() {
            RunningJobsResponse response = new RunningJobsResponse();
            Map<String, Set<Long>> runningJobs = new HashMap<>();
            runningJobs.put("job1", Collections.singleton(1L));
            runningJobs.put("job2", Collections.singleton(2L));
            runningJobs.put("job3", Collections.singleton(3L));
            
            response.setRunningJobs(runningJobs);
            
            assertEquals(3, response.getTotalRunningJobs());
        }

        @Test
        @DisplayName("setRunningJobs设置null应返回0")
        void setRunningJobsNullShouldReturnZero() {
            RunningJobsResponse response = new RunningJobsResponse();
            response.setRunningJobs(null);
            assertEquals(0, response.getTotalRunningJobs());
        }

        @Test
        @DisplayName("setTotalRunningJobs应直接设置值")
        void setTotalRunningJobsShouldSetDirectly() {
            RunningJobsResponse response = new RunningJobsResponse();
            response.setTotalRunningJobs(5);
            assertEquals(5, response.getTotalRunningJobs());
        }
    }
}
