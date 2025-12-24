package com.aoaojiao.model.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ScheduleJobInfo 单元测试
 */
@DisplayName("ScheduleJobInfo 测试")
class ScheduleJobInfoTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            ScheduleJobInfo info = new ScheduleJobInfo();
            assertNull(info.getJobName());
            assertNull(info.getScheduleEnabled());
            assertNull(info.getCronExpression());
            assertNull(info.getTimeZone());
            assertNull(info.getDescription());
            assertNull(info.getNextExecutionTime());
        }

        @Test
        @DisplayName("三参数构造函数应正确设置值")
        void shouldSetBasicValues() {
            ScheduleJobInfo info = new ScheduleJobInfo("testJob", true, "测试任务描述");
            
            assertEquals("testJob", info.getJobName());
            assertTrue(info.getScheduleEnabled());
            assertEquals("测试任务描述", info.getDescription());
            assertNull(info.getCronExpression());
            assertNull(info.getTimeZone());
            assertNull(info.getNextExecutionTime());
        }

        @Test
        @DisplayName("禁用调度的任务")
        void shouldCreateDisabledJob() {
            ScheduleJobInfo info = new ScheduleJobInfo("disabledJob", false, "禁用的任务");
            
            assertEquals("disabledJob", info.getJobName());
            assertFalse(info.getScheduleEnabled());
            assertEquals("禁用的任务", info.getDescription());
        }
    }

    @Nested
    @DisplayName("Setter测试")
    class SetterTest {

        @Test
        @DisplayName("setJobName应正确设置值")
        void setJobNameShouldWork() {
            ScheduleJobInfo info = new ScheduleJobInfo();
            info.setJobName("newJob");
            assertEquals("newJob", info.getJobName());
        }

        @Test
        @DisplayName("setScheduleEnabled应正确设置值")
        void setScheduleEnabledShouldWork() {
            ScheduleJobInfo info = new ScheduleJobInfo();
            info.setScheduleEnabled(true);
            assertTrue(info.getScheduleEnabled());
            
            info.setScheduleEnabled(false);
            assertFalse(info.getScheduleEnabled());
        }

        @Test
        @DisplayName("setCronExpression应正确设置值")
        void setCronExpressionShouldWork() {
            ScheduleJobInfo info = new ScheduleJobInfo();
            info.setCronExpression("0 0 12 * * ?");
            assertEquals("0 0 12 * * ?", info.getCronExpression());
        }

        @Test
        @DisplayName("setTimeZone应正确设置值")
        void setTimeZoneShouldWork() {
            ScheduleJobInfo info = new ScheduleJobInfo();
            info.setTimeZone("Asia/Shanghai");
            assertEquals("Asia/Shanghai", info.getTimeZone());
        }

        @Test
        @DisplayName("setDescription应正确设置值")
        void setDescriptionShouldWork() {
            ScheduleJobInfo info = new ScheduleJobInfo();
            info.setDescription("新的描述");
            assertEquals("新的描述", info.getDescription());
        }

        @Test
        @DisplayName("setNextExecutionTime应正确设置值")
        void setNextExecutionTimeShouldWork() {
            ScheduleJobInfo info = new ScheduleJobInfo();
            info.setNextExecutionTime("2024-01-01 12:00:00 CST");
            assertEquals("2024-01-01 12:00:00 CST", info.getNextExecutionTime());
        }
    }

    @Nested
    @DisplayName("完整对象测试")
    class FullObjectTest {

        @Test
        @DisplayName("应能设置所有属性")
        void shouldSetAllProperties() {
            ScheduleJobInfo info = new ScheduleJobInfo("fullJob", true, "完整任务");
            info.setCronExpression("0 0 12 * * ?");
            info.setTimeZone("Asia/Shanghai");
            info.setNextExecutionTime("2024-01-01 12:00:00 CST");
            
            assertEquals("fullJob", info.getJobName());
            assertTrue(info.getScheduleEnabled());
            assertEquals("完整任务", info.getDescription());
            assertEquals("0 0 12 * * ?", info.getCronExpression());
            assertEquals("Asia/Shanghai", info.getTimeZone());
            assertEquals("2024-01-01 12:00:00 CST", info.getNextExecutionTime());
        }
    }
}
