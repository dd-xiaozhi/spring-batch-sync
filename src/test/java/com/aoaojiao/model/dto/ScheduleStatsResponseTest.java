package com.aoaojiao.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ScheduleStatsResponse 单元测试
 */
@DisplayName("ScheduleStatsResponse 测试")
class ScheduleStatsResponseTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            ScheduleStatsResponse response = new ScheduleStatsResponse();
            assertNull(response.getTotalJobs());
            assertNull(response.getScheduledJobs());
            assertNull(response.getUnscheduledJobs());
            assertNull(response.getCurrentTime());
        }

        @Test
        @DisplayName("三参数构造函数应正确计算未调度任务数")
        void shouldCalculateUnscheduledJobs() {
            ScheduleStatsResponse response = new ScheduleStatsResponse(10, 6, "2024-01-01 12:00:00");
            assertEquals(10, response.getTotalJobs());
            assertEquals(6, response.getScheduledJobs());
            assertEquals(4, response.getUnscheduledJobs());
            assertEquals("2024-01-01 12:00:00", response.getCurrentTime());
        }

        @Test
        @DisplayName("所有任务都已调度时未调度数应为0")
        void shouldHaveZeroUnscheduledWhenAllScheduled() {
            ScheduleStatsResponse response = new ScheduleStatsResponse(5, 5, "2024-01-01 12:00:00");
            assertEquals(0, response.getUnscheduledJobs());
        }

        @Test
        @DisplayName("没有任务调度时未调度数应等于总数")
        void shouldHaveAllUnscheduledWhenNoneScheduled() {
            ScheduleStatsResponse response = new ScheduleStatsResponse(5, 0, "2024-01-01 12:00:00");
            assertEquals(5, response.getUnscheduledJobs());
        }
    }

    @Nested
    @DisplayName("Setter测试")
    class SetterTest {

        @Test
        @DisplayName("setTotalJobs应重新计算未调度数")
        void setTotalJobsShouldRecalculateUnscheduled() {
            ScheduleStatsResponse response = new ScheduleStatsResponse();
            response.setScheduledJobs(3);
            response.setTotalJobs(10);
            assertEquals(7, response.getUnscheduledJobs());
        }

        @Test
        @DisplayName("setScheduledJobs应重新计算未调度数")
        void setScheduledJobsShouldRecalculateUnscheduled() {
            ScheduleStatsResponse response = new ScheduleStatsResponse();
            response.setTotalJobs(10);
            response.setScheduledJobs(4);
            assertEquals(6, response.getUnscheduledJobs());
        }

        @Test
        @DisplayName("setUnscheduledJobs应直接设置值")
        void setUnscheduledJobsShouldSetDirectly() {
            ScheduleStatsResponse response = new ScheduleStatsResponse();
            response.setUnscheduledJobs(5);
            assertEquals(5, response.getUnscheduledJobs());
        }

        @Test
        @DisplayName("setCurrentTime应正确设置值")
        void setCurrentTimeShouldWork() {
            ScheduleStatsResponse response = new ScheduleStatsResponse();
            response.setCurrentTime("2024-12-25 00:00:00");
            assertEquals("2024-12-25 00:00:00", response.getCurrentTime());
        }
    }
}
