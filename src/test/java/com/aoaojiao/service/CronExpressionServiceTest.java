package com.aoaojiao.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CronExpressionService 单元测试
 */
@DisplayName("CronExpressionService 测试")
class CronExpressionServiceTest {

    private CronExpressionService cronExpressionService;

    @BeforeEach
    void setUp() {
        cronExpressionService = new CronExpressionService();
    }

    @Nested
    @DisplayName("isValidCronExpression 测试")
    class IsValidCronExpressionTest {

        @Test
        @DisplayName("有效的6字段Cron表达式应返回true")
        void shouldReturnTrueForValidCronExpression() {
            assertTrue(cronExpressionService.isValidCronExpression("0 0 12 * * ?"));
            assertTrue(cronExpressionService.isValidCronExpression("0 15 10 * * ?"));
            assertTrue(cronExpressionService.isValidCronExpression("0 0/5 * * * ?"));
        }

        @Test
        @DisplayName("null或空字符串应返回false")
        void shouldReturnFalseForNullOrEmpty() {
            assertFalse(cronExpressionService.isValidCronExpression(null));
            assertFalse(cronExpressionService.isValidCronExpression(""));
            assertFalse(cronExpressionService.isValidCronExpression("   "));
        }

        @Test
        @DisplayName("字段数量不正确应返回false")
        void shouldReturnFalseForInvalidFieldCount() {
            assertFalse(cronExpressionService.isValidCronExpression("0 0 12 * *"));
            assertFalse(cronExpressionService.isValidCronExpression("0 0 12 * * ? *"));
        }
    }

    @Nested
    @DisplayName("getNextExecutionTime 测试")
    class GetNextExecutionTimeTest {

        @Test
        @DisplayName("有效的Cron表达式应返回下次执行时间")
        void shouldReturnNextExecutionTimeForValidCron() {
            String result = cronExpressionService.getNextExecutionTime("0 0 12 * * ?", "Asia/Shanghai");
            assertNotNull(result);
            assertFalse(result.contains("无法解析"));
            assertFalse(result.contains("解析失败"));
        }

        @Test
        @DisplayName("无效的时区应返回错误信息")
        void shouldReturnErrorForInvalidTimeZone() {
            String result = cronExpressionService.getNextExecutionTime("0 0 12 * * ?", "Invalid/Zone");
            assertTrue(result.contains("解析失败"));
        }

        @Test
        @DisplayName("无效的Cron表达式应返回错误信息")
        void shouldReturnErrorForInvalidCron() {
            String result = cronExpressionService.getNextExecutionTime("invalid", "Asia/Shanghai");
            assertTrue(result.contains("解析失败") || result.contains("无法解析"));
        }
    }

    @Nested
    @DisplayName("describeCronExpression 测试")
    class DescribeCronExpressionTest {

        @Test
        @DisplayName("每天固定时间执行的表达式应返回正确描述")
        void shouldDescribeDailyExecution() {
            String description = cronExpressionService.describeCronExpression("0 0 12 * * ?");
            assertNotNull(description);
            assertTrue(description.contains("12") || description.contains("执行"));
        }

        @Test
        @DisplayName("每天固定时分执行的表达式应返回正确描述")
        void shouldDescribeDailyExecutionWithMinutes() {
            String description = cronExpressionService.describeCronExpression("0 30 10 * * ?");
            assertNotNull(description);
            assertTrue(description.contains("10") || description.contains("30") || description.contains("执行"));
        }

        @Test
        @DisplayName("无效表达式应返回无效提示")
        void shouldReturnInvalidForBadExpression() {
            String description = cronExpressionService.describeCronExpression("invalid");
            assertEquals("无效的Cron表达式", description);
        }

        @Test
        @DisplayName("每小时执行的表达式应返回正确描述")
        void shouldDescribeHourlyExecution() {
            String description = cronExpressionService.describeCronExpression("0 0 * * * ?");
            assertNotNull(description);
            assertTrue(description.contains("小时") || description.contains("执行"));
        }
    }
}
