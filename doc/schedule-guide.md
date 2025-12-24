# 定时任务使用指南

## 概述

Spring Batch 模板框架现已支持基于 Cron 表达式的定时任务调度，让批处理任务可以按照预定的时间自动执行。

## 功能特性

- ✅ **Cron 表达式支持**: 支持标准的 Cron 表达式定义执行时间
- ✅ **时区配置**: 支持自定义时区设置
- ✅ **自动注册**: 启用定时任务的批处理任务会自动注册到调度器
- ✅ **执行回调**: 提供任务执行前后的回调方法
- ✅ **REST 接口**: 提供 HTTP 接口查看和管理定时任务
- ✅ **线程池管理**: 使用独立的线程池执行定时任务，避免阻塞
- ✅ **容错处理**: 任务执行失败时提供详细的错误信息

## 快速开始

### 1. 创建定时任务

继承 `AbstractBatchJob` 并启用定时任务：

```java
@Component
public class MyScheduledJob implements AbstractBatchJob<String, String> {

    @Override
    public String getJobName() {
        return "myScheduledJob";
    }

    @Override
    public boolean isScheduleEnabled() {
        return true; // 启用定时任务
    }

    @Override
    public String getScheduleCron() {
        return "0 0 2 * * ?"; // 每天凌晨2点执行
    }

    @Override
    public String getScheduleZone() {
        return "Asia/Shanghai"; // 时区设置
    }

    // 实现其他抽象方法...
    @Override
    public ItemReader<String> createItemReader() { /* ... */ }
    
    @Override
    public ItemProcessor<String, String> createItemProcessor() { /* ... */ }
    
    @Override
    public ItemWriter<String> createItemWriter() { /* ... */ }
}
```

### 2. 添加执行回调（可选）

```java
@Override
public void beforeScheduledExecution() {
    System.out.println("任务开始执行前的准备工作");
    // 可以在这里进行数据预处理、环境检查等
}

@Override
public void afterScheduledExecution(boolean success, String message) {
    if (success) {
        System.out.println("任务执行成功: " + message);
        // 发送成功通知
    } else {
        System.err.println("任务执行失败: " + message);
        // 发送告警通知、记录错误日志等
    }
}
```

## Cron 表达式

### 格式说明

Cron 表达式格式：`秒 分 时 日 月 周`

- **秒**: 0-59
- **分**: 0-59  
- **时**: 0-23
- **日**: 1-31
- **月**: 1-12 或 JAN-DEC
- **周**: 0-7 或 SUN-SAT (0和7都表示周日)

### 常用表达式示例

```bash
# 每天凌晨2点执行
0 0 2 * * ?

# 每小时的第30分钟执行
0 30 * * * ?

# 每周一凌晨3点执行
0 0 3 * * MON

# 每月1号凌晨1点执行
0 0 1 1 * ?

# 工作日上午9点执行
0 0 9 * * MON-FRI

# 每5分钟执行一次
0 */5 * * * ?

# 每天上午10点、下午2点、下午6点执行
0 0 10,14,18 * * ?
```

### 特殊字符说明

- `*`: 匹配任意值
- `?`: 用于日和周字段，表示不指定值
- `-`: 表示范围，如 `1-5` 表示1到5
- `,`: 表示列举，如 `1,3,5` 表示1、3、5
- `/`: 表示增量，如 `0/5` 表示从0开始每5个单位
- `L`: 用于日字段，表示月份的最后一天
- `W`: 用于日字段，表示最近的工作日
- `#`: 用于周字段，表示第几个星期几

## REST 接口

### 查看所有任务的定时配置

```bash
curl http://localhost:8080/schedule/jobs
```

响应示例：
```json
{
  "scheduledDataSync": {
    "jobName": "scheduledDataSync",
    "scheduleEnabled": true,
    "cronExpression": "0 0 3 * * ?",
    "timeZone": "Asia/Shanghai",
    "description": "定时数据同步任务 - 每天凌晨3点执行数据同步",
    "nextExecutionTime": "2025-12-24T03:00:00+08:00"
  },
  "sampleDataSync": {
    "jobName": "sampleDataSync",
    "scheduleEnabled": false,
    "description": "Batch job: sampleDataSync"
  }
}
```

### 查看启用定时任务的任务

```bash
curl http://localhost:8080/schedule/enabled
```

### 查看定时任务统计信息

```bash
curl http://localhost:8080/schedule/stats
```

响应示例：
```json
{
  "totalJobs": 6,
  "scheduledJobs": 3,
  "unscheduledJobs": 3,
  "currentTime": "2025-12-23T17:00:00"
}
```

### 查看指定任务的定时配置

```bash
curl http://localhost:8080/schedule/job/{jobName}
```

## 配置选项

### 应用配置

在 `application.yml` 中配置定时任务相关参数：

```yaml
spring:
  task:
    scheduling:
      pool:
        size: 10  # 定时任务线程池大小
      thread-name-prefix: "batch-schedule-"  # 线程名前缀

logging:
  level:
    org.springframework.scheduling: DEBUG  # 启用定时任务调试日志
```

### 自定义线程池

```java
@Configuration
public class ScheduleConfig {

    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(20); // 增加线程池大小
        scheduler.setThreadNamePrefix("my-batch-schedule-");
        scheduler.setAwaitTerminationSeconds(60);
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.initialize();
        return scheduler;
    }
}
```

## 实际应用示例

### 1. 数据同步任务

```java
@Component
public class DailyDataSyncJob implements AbstractBatchJob<DataRecord, ProcessedData> {

    @Override
    public String getJobName() {
        return "dailyDataSync";
    }

    @Override
    public boolean isScheduleEnabled() {
        return true;
    }

    @Override
    public String getScheduleCron() {
        return "0 0 1 * * ?"; // 每天凌晨1点执行
    }

    @Override
    public String getJobDescription() {
        return "每日数据同步任务 - 同步前一天的业务数据";
    }

    @Override
    public void beforeScheduledExecution() {
        // 检查数据源连接
        // 清理临时文件
        // 发送开始通知
    }

    @Override
    public void afterScheduledExecution(boolean success, String message) {
        if (success) {
            // 发送成功邮件
            // 更新监控指标
        } else {
            // 发送告警
            // 记录错误日志
            // 通知运维人员
        }
    }

    // 实现业务逻辑...
}
```

### 2. 报表生成任务

```java
@Component
public class WeeklyReportJob implements AbstractBatchJob<ReportData, Report> {

    @Override
    public String getJobName() {
        return "weeklyReport";
    }

    @Override
    public boolean isScheduleEnabled() {
        return true;
    }

    @Override
    public String getScheduleCron() {
        return "0 0 8 * * MON"; // 每周一上午8点执行
    }

    @Override
    public String getScheduleZone() {
        return "Asia/Shanghai";
    }

    @Override
    public void beforeScheduledExecution() {
        System.out.println("开始生成周报 - " + LocalDateTime.now());
    }

    @Override
    public void afterScheduledExecution(boolean success, String message) {
        if (success) {
            // 发送周报邮件给相关人员
            sendWeeklyReportEmail();
        }
    }

    // 实现报表生成逻辑...
}
```

### 3. 数据清理任务

```java
@Component
public class DataCleanupJob implements AbstractBatchJob<OldRecord, Void> {

    @Override
    public String getJobName() {
        return "dataCleanup";
    }

    @Override
    public boolean isScheduleEnabled() {
        return true;
    }

    @Override
    public String getScheduleCron() {
        return "0 0 2 1 * ?"; // 每月1号凌晨2点执行
    }

    @Override
    public String getJobDescription() {
        return "数据清理任务 - 清理超过6个月的历史数据";
    }

    @Override
    public void afterScheduledExecution(boolean success, String message) {
        if (success) {
            // 记录清理统计信息
            // 更新存储空间监控
        }
    }

    // 实现数据清理逻辑...
}
```

## 监控和告警

### 1. 日志监控

```java
@Override
public void afterScheduledExecution(boolean success, String message) {
    // 记录执行日志
    if (success) {
        log.info("定时任务执行成功: {} - {}", getJobName(), message);
    } else {
        log.error("定时任务执行失败: {} - {}", getJobName(), message);
    }
    
    // 发送监控指标
    meterRegistry.counter("batch.scheduled.execution", 
            "job", getJobName(), 
            "status", success ? "success" : "failure")
            .increment();
}
```

### 2. 邮件通知

```java
@Autowired
private EmailService emailService;

@Override
public void afterScheduledExecution(boolean success, String message) {
    if (!success) {
        emailService.sendAlert(
            "批处理任务执行失败",
            String.format("任务: %s\n时间: %s\n错误: %s", 
                getJobName(), LocalDateTime.now(), message)
        );
    }
}
```

### 3. 钉钉/企业微信通知

```java
@Override
public void afterScheduledExecution(boolean success, String message) {
    if (!success) {
        dingTalkService.sendMessage(
            String.format("🚨 批处理任务失败\n任务: %s\n时间: %s\n详情: %s", 
                getJobName(), LocalDateTime.now(), message)
        );
    }
}
```

## 最佳实践

### 1. 任务设计原则

- **幂等性**: 确保任务可以重复执行而不产生副作用
- **容错性**: 处理异常情况，避免单个数据错误导致整个任务失败
- **监控性**: 添加适当的日志和监控指标
- **可恢复性**: 支持任务中断后的恢复机制

### 2. 时间安排建议

- **避免高峰期**: 将耗时任务安排在业务低峰期
- **错开执行**: 多个任务避免同时执行，防止资源竞争
- **合理间隔**: 根据数据量和处理时间合理设置执行频率

### 3. 资源管理

- **内存控制**: 合理设置 chunk 大小，避免内存溢出
- **连接池**: 合理配置数据库连接池大小
- **线程池**: 根据任务数量调整定时任务线程池大小

### 4. 错误处理

- **重试机制**: 对于临时性错误实现重试逻辑
- **告警机制**: 及时通知相关人员处理异常
- **日志记录**: 详细记录执行过程和错误信息

## 故障排除

### 常见问题

1. **任务未执行**
   - 检查 `isScheduleEnabled()` 是否返回 `true`
   - 验证 Cron 表达式是否正确
   - 查看应用启动日志中的定时任务注册信息

2. **时区问题**
   - 确认 `getScheduleZone()` 返回正确的时区
   - 检查服务器系统时区设置

3. **任务执行失败**
   - 查看任务执行日志
   - 检查数据源连接状态
   - 验证任务逻辑是否正确

4. **性能问题**
   - 调整 chunk 大小
   - 优化数据库查询
   - 增加线程池大小

### 调试技巧

1. 启用调试日志：
   ```yaml
   logging:
     level:
       org.springframework.scheduling: DEBUG
       com.aoaojiao: DEBUG
   ```

2. 手动执行任务进行测试：
   ```bash
   curl -X POST http://localhost:8080/job/start/{jobName}
   ```

3. 查看定时任务注册情况：
   ```bash
   curl http://localhost:8080/schedule/jobs
   ```

## 总结

定时任务功能为 Spring Batch 模板框架提供了强大的自动化能力，通过简单的配置就能实现复杂的定时调度需求。结合框架的其他特性，可以构建出高效、可靠的批处理系统。