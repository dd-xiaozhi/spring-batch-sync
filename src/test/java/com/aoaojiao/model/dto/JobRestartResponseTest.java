package com.aoaojiao.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JobRestartResponse 单元测试
 */
@DisplayName("JobRestartResponse 测试")
class JobRestartResponseTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            JobRestartResponse response = new JobRestartResponse();
            assertNull(response.getStopResult());
            assertNull(response.getNewExecutionId());
            assertNull(response.getStatus());
        }

        @Test
        @DisplayName("三参数构造函数应正确设置所有值")
        void shouldSetAllValues() {
            JobStopResponse stopResult = new JobStopResponse(
                    Arrays.asList(1L, 2L), Collections.emptyList());
            
            JobRestartResponse response = new JobRestartResponse(stopResult, 3L, "STARTED");
            
            assertEquals(stopResult, response.getStopResult());
            assertEquals(3L, response.getNewExecutionId());
            assertEquals("STARTED", response.getStatus());
        }

        @Test
        @DisplayName("允许null值")
        void shouldAllowNullValues() {
            JobRestartResponse response = new JobRestartResponse(null, null, null);
            assertNull(response.getStopResult());
            assertNull(response.getNewExecutionId());
            assertNull(response.getStatus());
        }
    }

    @Nested
    @DisplayName("Setter测试")
    class SetterTest {

        @Test
        @DisplayName("setStopResult应正确设置值")
        void setStopResultShouldWork() {
            JobRestartResponse response = new JobRestartResponse();
            JobStopResponse stopResult = new JobStopResponse(
                    Collections.singletonList(1L), Collections.emptyList());
            response.setStopResult(stopResult);
            assertEquals(stopResult, response.getStopResult());
        }

        @Test
        @DisplayName("setNewExecutionId应正确设置值")
        void setNewExecutionIdShouldWork() {
            JobRestartResponse response = new JobRestartResponse();
            response.setNewExecutionId(100L);
            assertEquals(100L, response.getNewExecutionId());
        }

        @Test
        @DisplayName("setStatus应正确设置值")
        void setStatusShouldWork() {
            JobRestartResponse response = new JobRestartResponse();
            response.setStatus("COMPLETED");
            assertEquals("COMPLETED", response.getStatus());
        }
    }
}
