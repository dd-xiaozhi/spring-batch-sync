package com.aoaojiao.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * StopAllJobsResponse 单元测试
 */
@DisplayName("StopAllJobsResponse 测试")
class StopAllJobsResponseTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            StopAllJobsResponse response = new StopAllJobsResponse();
            assertNull(response.getStoppedJobs());
            assertNull(response.getStoppedJobCount());
            assertNull(response.getErrors());
        }

        @Test
        @DisplayName("两参数构造函数应正确计算停止任务数")
        void shouldCalculateStoppedJobCount() {
            Map<String, List<Long>> stoppedJobs = new HashMap<>();
            stoppedJobs.put("job1", Arrays.asList(1L, 2L));
            stoppedJobs.put("job2", Collections.singletonList(3L));
            List<String> errors = Collections.singletonList("error1");
            
            StopAllJobsResponse response = new StopAllJobsResponse(stoppedJobs, errors);
            
            assertEquals(2, response.getStoppedJobCount());
            assertEquals(stoppedJobs, response.getStoppedJobs());
            assertEquals(errors, response.getErrors());
        }

        @Test
        @DisplayName("空Map应返回0停止任务数")
        void shouldReturnZeroForEmptyMap() {
            StopAllJobsResponse response = new StopAllJobsResponse(Collections.emptyMap(), Collections.emptyList());
            assertEquals(0, response.getStoppedJobCount());
        }

        @Test
        @DisplayName("null Map应返回0停止任务数")
        void shouldReturnZeroForNullMap() {
            StopAllJobsResponse response = new StopAllJobsResponse(null, null);
            assertEquals(0, response.getStoppedJobCount());
        }
    }

    @Nested
    @DisplayName("Setter测试")
    class SetterTest {

        @Test
        @DisplayName("setStoppedJobs应重新计算停止任务数")
        void setStoppedJobsShouldRecalculateCount() {
            StopAllJobsResponse response = new StopAllJobsResponse();
            Map<String, List<Long>> stoppedJobs = new HashMap<>();
            stoppedJobs.put("job1", Collections.singletonList(1L));
            stoppedJobs.put("job2", Collections.singletonList(2L));
            stoppedJobs.put("job3", Collections.singletonList(3L));
            
            response.setStoppedJobs(stoppedJobs);
            
            assertEquals(3, response.getStoppedJobCount());
        }

        @Test
        @DisplayName("setStoppedJobs设置null应返回0")
        void setStoppedJobsNullShouldReturnZero() {
            StopAllJobsResponse response = new StopAllJobsResponse();
            response.setStoppedJobs(null);
            assertEquals(0, response.getStoppedJobCount());
        }

        @Test
        @DisplayName("setStoppedJobCount应直接设置值")
        void setStoppedJobCountShouldSetDirectly() {
            StopAllJobsResponse response = new StopAllJobsResponse();
            response.setStoppedJobCount(5);
            assertEquals(5, response.getStoppedJobCount());
        }

        @Test
        @DisplayName("setErrors应正确设置值")
        void setErrorsShouldWork() {
            StopAllJobsResponse response = new StopAllJobsResponse();
            List<String> errors = Arrays.asList("error1", "error2");
            response.setErrors(errors);
            assertEquals(errors, response.getErrors());
        }
    }
}
