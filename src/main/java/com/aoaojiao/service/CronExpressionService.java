package com.aoaojiao.service;

import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cron表达式解析服务
 * 提供Cron表达式的解析和下次执行时间计算功能
 */
@Service
public class CronExpressionService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 计算下次执行时间
     * 
     * @param cronExpression Cron表达式 (格式: 秒 分 时 日 月 周)
     * @param timeZone 时区
     * @return 下次执行时间的字符串表示
     */
    public String getNextExecutionTime(String cronExpression, String timeZone) {
        try {
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of(timeZone));
            ZonedDateTime nextExecution = calculateNextExecution(cronExpression, now);
            
            if (nextExecution != null) {
                return nextExecution.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z"));
            } else {
                return "无法解析Cron表达式: " + cronExpression;
            }
            
        } catch (Exception e) {
            return "解析失败: " + e.getMessage();
        }
    }

    /**
     * 计算下次执行时间
     * 
     * @param cronExpression Cron表达式
     * @param from 起始时间
     * @return 下次执行时间
     */
    private ZonedDateTime calculateNextExecution(String cronExpression, ZonedDateTime from) {
        try {
            String[] parts = cronExpression.trim().split("\\s+");
            if (parts.length != 6) {
                throw new IllegalArgumentException("Cron表达式必须包含6个字段: 秒 分 时 日 月 周");
            }

            String seconds = parts[0];
            String minutes = parts[1];
            String hours = parts[2];
            String dayOfMonth = parts[3];
            String month = parts[4];
            String dayOfWeek = parts[5];

            // 从当前时间的下一分钟开始计算
            ZonedDateTime candidate = from.plusMinutes(1).withSecond(0).withNano(0);
            
            // 最多向前查找一年
            ZonedDateTime maxTime = from.plusYears(1);
            
            while (candidate.isBefore(maxTime)) {
                if (matchesCronExpression(candidate, seconds, minutes, hours, dayOfMonth, month, dayOfWeek)) {
                    return candidate;
                }
                candidate = candidate.plusMinutes(1);
            }
            
            return null;
        } catch (Exception e) {
            throw new RuntimeException("解析Cron表达式失败: " + cronExpression, e);
        }
    }

    /**
     * 检查给定时间是否匹配Cron表达式
     */
    private boolean matchesCronExpression(ZonedDateTime dateTime, String seconds, String minutes, 
                                        String hours, String dayOfMonth, String month, String dayOfWeek) {
        
        return matchesField(dateTime.getSecond(), seconds, 0, 59) &&
               matchesField(dateTime.getMinute(), minutes, 0, 59) &&
               matchesField(dateTime.getHour(), hours, 0, 23) &&
               matchesField(dateTime.getMonthValue(), month, 1, 12) &&
               (matchesDayOfMonth(dateTime, dayOfMonth) || matchesDayOfWeek(dateTime, dayOfWeek));
    }

    /**
     * 检查字段是否匹配
     */
    private boolean matchesField(int value, String expression, int min, int max) {
        if ("*".equals(expression)) {
            return true;
        }
        
        if ("?".equals(expression)) {
            return true;
        }
        
        // 处理数字
        if (expression.matches("\\d+")) {
            return value == Integer.parseInt(expression);
        }
        
        // 处理范围 (例如: 1-5)
        if (expression.contains("-")) {
            String[] range = expression.split("-");
            if (range.length == 2) {
                int start = Integer.parseInt(range[0]);
                int end = Integer.parseInt(range[1]);
                return value >= start && value <= end;
            }
        }
        
        // 处理列表 (例如: 1,3,5)
        if (expression.contains(",")) {
            String[] values = expression.split(",");
            for (String v : values) {
                if (matchesField(value, v.trim(), min, max)) {
                    return true;
                }
            }
            return false;
        }
        
        // 处理步长 (例如: */5, 0-30/5)
        if (expression.contains("/")) {
            String[] parts = expression.split("/");
            if (parts.length == 2) {
                int step = Integer.parseInt(parts[1]);
                String baseExpression = parts[0];
                
                if ("*".equals(baseExpression)) {
                    return (value - min) % step == 0;
                } else if (baseExpression.contains("-")) {
                    String[] range = baseExpression.split("-");
                    if (range.length == 2) {
                        int start = Integer.parseInt(range[0]);
                        int end = Integer.parseInt(range[1]);
                        return value >= start && value <= end && (value - start) % step == 0;
                    }
                } else if (baseExpression.matches("\\d+")) {
                    int start = Integer.parseInt(baseExpression);
                    return value >= start && (value - start) % step == 0;
                }
            }
        }
        
        return false;
    }

    /**
     * 检查日期是否匹配
     */
    private boolean matchesDayOfMonth(ZonedDateTime dateTime, String dayOfMonth) {
        if ("?".equals(dayOfMonth) || "*".equals(dayOfMonth)) {
            return true;
        }
        
        // 处理最后一天 (L)
        if ("L".equals(dayOfMonth)) {
            return dateTime.getDayOfMonth() == dateTime.toLocalDate().lengthOfMonth();
        }
        
        // 处理工作日 (W)
        if (dayOfMonth.endsWith("W")) {
            // 简化处理，这里不实现完整的工作日逻辑
            return false;
        }
        
        return matchesField(dateTime.getDayOfMonth(), dayOfMonth, 1, 31);
    }

    /**
     * 检查星期是否匹配
     */
    private boolean matchesDayOfWeek(ZonedDateTime dateTime, String dayOfWeek) {
        if ("?".equals(dayOfWeek) || "*".equals(dayOfWeek)) {
            return true;
        }
        
        // 转换Java的星期值 (1=Monday) 到Cron的星期值 (1=Sunday)
        int cronDayOfWeek = dateTime.getDayOfWeek().getValue() % 7 + 1;
        
        // 处理最后一个星期几 (例如: 5L 表示最后一个星期五)
        if (dayOfWeek.endsWith("L")) {
            // 简化处理，这里不实现完整的最后星期几逻辑
            return false;
        }
        
        // 处理第几个星期几 (例如: 1#2 表示第二个星期一)
        if (dayOfWeek.contains("#")) {
            // 简化处理，这里不实现完整的第几个星期几逻辑
            return false;
        }
        
        return matchesField(cronDayOfWeek, dayOfWeek, 1, 7);
    }

    /**
     * 验证Cron表达式格式是否正确
     */
    public boolean isValidCronExpression(String cronExpression) {
        try {
            if (cronExpression == null || cronExpression.trim().isEmpty()) {
                return false;
            }
            
            String[] parts = cronExpression.trim().split("\\s+");
            return parts.length == 6;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取Cron表达式的描述
     */
    public String describeCronExpression(String cronExpression) {
        try {
            if (!isValidCronExpression(cronExpression)) {
                return "无效的Cron表达式";
            }
            
            String[] parts = cronExpression.trim().split("\\s+");
            StringBuilder description = new StringBuilder();
            
            // 简化的描述生成
            if ("0".equals(parts[0]) && "0".equals(parts[1])) {
                if (parts[2].matches("\\d+")) {
                    description.append("每天").append(parts[2]).append("点执行");
                } else if ("*".equals(parts[2])) {
                    description.append("每小时执行");
                }
            } else if ("0".equals(parts[0])) {
                if (parts[1].matches("\\d+") && parts[2].matches("\\d+")) {
                    description.append("每天").append(parts[2]).append("点").append(parts[1]).append("分执行");
                }
            }
            
            if (description.isEmpty()) {
                description.append("自定义时间执行: ").append(cronExpression);
            }
            
            return description.toString();
        } catch (Exception e) {
            return "无法解析表达式描述";
        }
    }
}