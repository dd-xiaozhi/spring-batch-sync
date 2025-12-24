package com.aoaojiao.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JobExecutionResponse 单元测试
 */
@DisplayName("JobExecutionResponse 测试")
class JobExecutionResponseTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            JobExecutionResponse response = new JobExecutionResponse();
            assertNull(response.getExecutionId());
            assertNull(response.getStatus());
            assertNull(response.getStartTime());
            assertNull(response.getEndTime());
        }

        @Test
        @DisplayName("三参数构造函数应正确设置值")
        void shouldSetValues() {
            LocalDateTime startTime = LocalDateTime.now();
            JobExecutionResponse response = new JobExecutionResponse(1L, "STARTED", startTime);
            
            assertEquals(1L, response.getExecutionId());
            assertEquals("STARTED", response.getStatus());
            assertEquals(startTime, response.getStartTime());
            assertNull(response.getEndTime());
        }
    }

    @Nested
    @DisplayName("Getter/Setter测试")
    class GetterSetterTest {

        @Test
        @DisplayName("setExecutionId应正确设置值")
        void setExecutionIdShouldWork() {
            JobExecutionResponse response = new JobExecutionResponse();
            response.setExecutionId(100L);
            assertEquals(100L, response.getExecutionId());
        }

        @Test
        @DisplayName("setStatus应正确设置值")
        void setStatusShouldWork() {
            JobExecutionResponse response = new JobExecutionResponse();
            response.setStatus("COMPLETED");
            assertEquals("COMPLETED", response.getStatus());
        }

        @Test
        @DisplayName("setStartTime应正确设置值")
        void setStartTimeShouldWork() {
            JobExecutionResponse response = new JobExecutionResponse();
            LocalDateTime time = LocalDateTime.of(2024, 1, 1, 12, 0, 0);
            response.setStartTime(time);
            assertEquals(time, response.getStartTime());
        }

        @Test
        @DisplayName("setEndTime应正确设置值")
        void setEndTimeShouldWork() {
            JobExecutionResponse response = new JobExecutionResponse();
            LocalDateTime time = LocalDateTime.of(2024, 1, 1, 13, 0, 0);
            response.setEndTime(time);
            assertEquals(time, response.getEndTime());
        }
    }
}
