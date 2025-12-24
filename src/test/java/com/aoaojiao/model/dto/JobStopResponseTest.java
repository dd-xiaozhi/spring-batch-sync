package com.aoaojiao.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JobStopResponse 单元测试
 */
@DisplayName("JobStopResponse 测试")
class JobStopResponseTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            JobStopResponse response = new JobStopResponse();
            assertNull(response.getStoppedExecutions());
            assertNull(response.getStoppedCount());
            assertNull(response.getErrors());
        }

        @Test
        @DisplayName("两参数构造函数应正确计算停止数量")
        void shouldCalculateStoppedCount() {
            List<Long> stopped = Arrays.asList(1L, 2L, 3L);
            List<String> errors = Collections.singletonList("error1");
            
            JobStopResponse response = new JobStopResponse(stopped, errors);
            
            assertEquals(3, response.getStoppedCount());
            assertEquals(stopped, response.getStoppedExecutions());
            assertEquals(errors, response.getErrors());
        }

        @Test
        @DisplayName("空列表应返回0停止数量")
        void shouldReturnZeroForEmptyList() {
            JobStopResponse response = new JobStopResponse(Collections.emptyList(), Collections.emptyList());
            assertEquals(0, response.getStoppedCount());
        }

        @Test
        @DisplayName("null列表应返回0停止数量")
        void shouldReturnZeroForNullList() {
            JobStopResponse response = new JobStopResponse(null, null);
            assertEquals(0, response.getStoppedCount());
        }
    }

    @Nested
    @DisplayName("Setter测试")
    class SetterTest {

        @Test
        @DisplayName("setStoppedExecutions应重新计算停止数量")
        void setStoppedExecutionsShouldRecalculateCount() {
            JobStopResponse response = new JobStopResponse();
            response.setStoppedExecutions(Arrays.asList(1L, 2L));
            assertEquals(2, response.getStoppedCount());
        }

        @Test
        @DisplayName("setStoppedExecutions设置null应返回0")
        void setStoppedExecutionsNullShouldReturnZero() {
            JobStopResponse response = new JobStopResponse();
            response.setStoppedExecutions(null);
            assertEquals(0, response.getStoppedCount());
        }

        @Test
        @DisplayName("setStoppedCount应直接设置值")
        void setStoppedCountShouldSetDirectly() {
            JobStopResponse response = new JobStopResponse();
            response.setStoppedCount(5);
            assertEquals(5, response.getStoppedCount());
        }

        @Test
        @DisplayName("setErrors应正确设置值")
        void setErrorsShouldWork() {
            JobStopResponse response = new JobStopResponse();
            List<String> errors = Arrays.asList("error1", "error2");
            response.setErrors(errors);
            assertEquals(errors, response.getErrors());
        }
    }
}
