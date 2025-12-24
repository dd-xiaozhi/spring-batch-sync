# 使用示例和最佳实践

## 如何创建新的批处理任务

### 1. 基础任务示例

```java
@Component
public class MyCustomSyncJob implements AbstractBatchJob<InputData, OutputData> {

    @Override
    public String getJobName() {
        return "myCustomSync";  // 任务名称，必须唯一
    }

    @Override
    public ItemReader<InputData> createItemReader() {
        // 实现数据读取逻辑
        // 可以从数据库、文件、API等读取数据
        return new MyCustomItemReader();
    }

    @Override
    public ItemProcessor<InputData, OutputData> createItemProcessor() {
        // 实现数据处理逻辑
        return inputData -> {
            // 处理业务逻辑
            OutputData outputData = new OutputData();
            outputData.setProcessedValue(inputData.getValue() * 2);
            return outputData;
        };
    }

    @Override
    public ItemWriter<OutputData> createItemWriter() {
        // 实现数据写入逻辑
        // 可以写入数据库、文件、调用API等
        return items -> {
            for (OutputData item : items) {
                // 写入逻辑
                System.out.println("写入数据: " + item);
            }
        };
    }

    @Override
    public int getChunkSize() {
        return 100;  // 每次处理100条数据
    }
}
```

### 2. 数据库读取示例

```java
@Component
public class DatabaseSyncJob implements AbstractBatchJob<User, UserDto> {

    @Autowired
    private UserRepository userRepository;

    @Override
    public String getJobName() {
        return "databaseSync";
    }

    @Override
    public ItemReader<User> createItemReader() {
        // 使用JPA分页读取
        return new RepositoryItemReaderBuilder<User>()
                .name("userReader")
                .repository(userRepository)
                .methodName("findAll")
                .pageSize(100)
                .sorts(Collections.singletonMap("id", Sort.Direction.ASC))
                .build();
    }

    @Override
    public ItemProcessor<User, UserDto> createItemProcessor() {
        return user -> {
            UserDto dto = new UserDto();
            dto.setId(user.getId());
            dto.setName(user.getName());
            dto.setEmail(user.getEmail());
            // 添加业务处理逻辑
            return dto;
        };
    }

    @Override
    public ItemWriter<UserDto> createItemWriter() {
        // 写入到外部系统
        return items -> {
            for (UserDto item : items) {
                // 调用外部API或写入其他数据库
                externalService.syncUser(item);
            }
        };
    }
}
```

### 3. MongoDB 任务示例

```java
@Component
public class MongoProductSyncJob implements AbstractBatchJob<Product, ProductSummary> {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public String getJobName() {
        return "mongoProductSync";
    }

    @Override
    public ItemReader<Product> createItemReader() {
        // 使用MongoDB ItemReader
        return new MongoItemReaderBuilder<Product>()
                .name("productReader")
                .template(mongoTemplate)
                .targetType(Product.class)
                .jsonQuery("{'stock': {$gt: 0}}")  // 查询库存大于0的产品
                .sorts(Map.of("createdAt", Sort.Direction.ASC))
                .build();
    }

    @Override
    public ItemProcessor<Product, ProductSummary> createItemProcessor() {
        return product -> {
            // 处理产品数据，生成汇总
            BigDecimal totalValue = product.getPrice().multiply(new BigDecimal(product.getStock()));
            String status = product.getStock() < 10 ? "LOW_STOCK" : "ACTIVE";
            
            return new ProductSummary(
                product.getId(),
                product.getName(),
                product.getCategory(),
                totalValue,
                product.getStock(),
                status
            );
        };
    }

    @Override
    public ItemWriter<ProductSummary> createItemWriter() {
        // 使用MongoDB ItemWriter
        return new MongoItemWriterBuilder<ProductSummary>()
                .template(mongoTemplate)
                .collection("product_summaries")
                .build();
    }
}
```

### 4. 文件处理示例

```java
@Component
public class FileSyncJob implements AbstractBatchJob<String, ProcessedData> {

    @Override
    public String getJobName() {
        return "fileSync";
    }

    @Override
    public ItemReader<String> createItemReader() {
        // 读取CSV文件
        return new FlatFileItemReaderBuilder<String>()
                .name("fileReader")
                .resource(new ClassPathResource("data.csv"))
                .delimited()
                .names("column1", "column2", "column3")
                .targetType(String.class)
                .build();
    }

    @Override
    public ItemProcessor<String, ProcessedData> createItemProcessor() {
        return line -> {
            // 处理文件行数据
            ProcessedData data = new ProcessedData();
            // 解析和处理逻辑
            return data;
        };
    }

    @Override
    public ItemWriter<ProcessedData> createItemWriter() {
        // 写入到数据库
        return new JdbcBatchItemWriterBuilder<ProcessedData>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("INSERT INTO processed_data (field1, field2) VALUES (:field1, :field2)")
                .dataSource(dataSource)
                .build();
    }
}
```

### 5. 定时任务示例

```java
@Component
public class ScheduledReportJob implements AbstractBatchJob<ReportData, Report> {

    @Override
    public String getJobName() {
        return "scheduledReport";
    }

    @Override
    public boolean isScheduleEnabled() {
        return true; // 启用定时任务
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
            // 发送报告邮件
            sendReportEmail();
        } else {
            // 发送告警
            sendAlert(message);
        }
    }

    // 实现其他抽象方法...
}
```

## 任务执行方式

### 1. REST API 执行

```bash
# 查看所有任务
curl http://localhost:8080/job/jobs

# 启动任务
curl -X POST http://localhost:8080/job/start/myCustomSync

# 停止任务
curl -X POST http://localhost:8080/job/stop/myCustomSync

# 查看任务状态
curl http://localhost:8080/job/status/myCustomSync

# 查看正在运行的任务
curl http://localhost:8080/job/running

# 重启任务
curl -X POST http://localhost:8080/job/restart/myCustomSync
```

### 2. 带参数启动任务

```bash
# 使用自定义参数启动任务
curl -X POST http://localhost:8080/job/start/myCustomSync \
  -H "Content-Type: application/json" \
  -d '{"param1": "value1", "param2": "value2"}'
```

### 3. 程序化执行

```java
@Service
public class BatchService {
    
    @Autowired
    private JobManagementService jobManagementService;
    
    public void runJob(String jobName, Map<String, String> parameters) {
        JobManagementService.JobExecutionResult result = 
            jobManagementService.startJob(jobName, parameters);
        
        if (result.isSuccess()) {
            System.out.println("任务启动成功: " + result.getMessage());
        } else {
            System.err.println("任务启动失败: " + result.getMessage());
        }
    }
}
```

## 高级配置

### 1. 自定义监听器

```java
@Component
public class MyJobWithListener implements AbstractBatchJob<String, String> {
    
    // ... 其他方法实现
    
    public class MyJobExecutionListener implements JobExecutionListener {
        @Override
        public void beforeJob(JobExecution jobExecution) {
            System.out.println("任务开始执行: " + jobExecution.getJobInstance().getJobName());
        }

        @Override
        public void afterJob(JobExecution jobExecution) {
            System.out.println("任务执行完成: " + jobExecution.getStatus());
        }
    }
}
```

### 2. 错误处理

```java
@Override
public ItemProcessor<InputData, OutputData> createItemProcessor() {
    return item -> {
        try {
            // 处理逻辑
            return processItem(item);
        } catch (Exception e) {
            // 记录错误日志
            log.error("处理数据失败: {}", item, e);
            
            // 可以选择跳过或抛出异常
            if (isRetryableError(e)) {
                throw e; // 触发重试
            } else {
                return null; // 跳过该项
            }
        }
    };
}
```

### 3. 条件执行

```java
@Override
public ItemProcessor<InputData, OutputData> createItemProcessor() {
    return item -> {
        // 根据条件决定是否处理
        if (shouldProcess(item)) {
            return processItem(item);
        }
        return null; // 跳过
    };
}
```

### 4. 批量写入优化

```java
@Override
public ItemWriter<OutputData> createItemWriter() {
    return items -> {
        // 批量处理提高性能
        List<OutputData> batch = new ArrayList<>();
        
        for (OutputData item : items) {
            batch.add(item);
            
            // 每100条批量写入一次
            if (batch.size() >= 100) {
                batchWrite(batch);
                batch.clear();
            }
        }
        
        // 处理剩余数据
        if (!batch.isEmpty()) {
            batchWrite(batch);
        }
    };
}
```

## 性能优化

### 1. 合理设置 Chunk 大小

```java
@Override
public int getChunkSize() {
    // 根据数据大小和处理复杂度调整
    // 小数据量：10-50
    // 中等数据量：100-500
    // 大数据量：1000-5000
    return 500;
}
```

### 2. 并行处理

```java
@Configuration
public class ParallelJobConfig {
    
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("batch-");
        executor.initialize();
        return executor;
    }
}
```

### 3. 分区处理

```java
@Component
public class PartitionedJob implements AbstractBatchJob<Data, ProcessedData> {
    
    // 实现分区逻辑，将大任务分解为多个小任务并行执行
    public Step createPartitionedStep() {
        return new StepBuilder("partitionedStep", jobRepository)
                .partitioner("slaveStep", partitioner())
                .step(slaveStep())
                .gridSize(4) // 4个分区
                .taskExecutor(taskExecutor())
                .build();
    }
}
```

## 监控和调试

### 1. 添加监控指标

```java
@Component
public class MonitoredJob implements AbstractBatchJob<Data, ProcessedData> {
    
    @Autowired
    private MeterRegistry meterRegistry;
    
    @Override
    public ItemProcessor<Data, ProcessedData> createItemProcessor() {
        return item -> {
            Timer.Sample sample = Timer.start(meterRegistry);
            try {
                ProcessedData result = processItem(item);
                sample.stop(Timer.builder("batch.process.time")
                        .tag("job", getJobName())
                        .register(meterRegistry));
                return result;
            } catch (Exception e) {
                meterRegistry.counter("batch.process.error", 
                        "job", getJobName(), 
                        "error", e.getClass().getSimpleName())
                        .increment();
                throw e;
            }
        };
    }
}
```

### 2. 详细日志记录

```java
@Override
public ItemWriter<ProcessedData> createItemWriter() {
    return items -> {
        log.info("开始写入 {} 条数据", items.size());
        
        int successCount = 0;
        int errorCount = 0;
        
        for (ProcessedData item : items) {
            try {
                writeItem(item);
                successCount++;
            } catch (Exception e) {
                log.error("写入数据失败: {}", item, e);
                errorCount++;
            }
        }
        
        log.info("写入完成 - 成功: {}, 失败: {}", successCount, errorCount);
    };
}
```

## 最佳实践

### 1. 任务设计原则

- **单一职责**: 每个任务只负责一个明确的业务功能
- **幂等性**: 确保任务可以重复执行而不产生副作用
- **容错性**: 处理异常情况，避免单个数据错误导致整个任务失败
- **可监控**: 添加适当的日志和监控指标
- **可测试**: 每个组件都应该可以独立测试

### 2. 性能优化建议

- **合理设置 chunk 大小**: 根据数据量和处理复杂度调整
- **使用批量操作**: 减少数据库交互次数
- **优化查询**: 使用索引，避免全表扫描
- **内存管理**: 及时释放不需要的对象
- **连接池配置**: 合理配置数据库连接池大小

### 3. 错误处理策略

- **分类处理**: 区分业务错误和系统错误
- **重试机制**: 对临时性错误实现重试
- **跳过策略**: 对于数据质量问题可以选择跳过
- **告警通知**: 及时通知相关人员处理异常
- **详细日志**: 记录足够的信息用于问题排查

### 4. 测试策略

```java
@SpringBootTest
class MyCustomSyncJobTest {
    
    @Autowired
    private MyCustomSyncJob job;
    
    @Test
    void testItemReader() {
        ItemReader<InputData> reader = job.createItemReader();
        // 测试读取逻辑
    }
    
    @Test
    void testItemProcessor() {
        ItemProcessor<InputData, OutputData> processor = job.createItemProcessor();
        // 测试处理逻辑
    }
    
    @Test
    void testItemWriter() {
        ItemWriter<OutputData> writer = job.createItemWriter();
        // 测试写入逻辑
    }
}
```

## 常见问题和解决方案

### 1. 内存溢出

**问题**: 处理大量数据时出现 OutOfMemoryError

**解决方案**:
- 减小 chunk 大小
- 优化数据结构，减少内存占用
- 增加 JVM 堆内存
- 使用流式处理

### 2. 任务执行缓慢

**问题**: 任务执行时间过长

**解决方案**:
- 优化数据库查询，添加索引
- 增大 chunk 大小（在内存允许的情况下）
- 使用并行处理
- 优化业务逻辑

### 3. 数据一致性问题

**问题**: 任务执行过程中数据不一致

**解决方案**:
- 使用事务管理
- 实现幂等性
- 添加数据校验
- 使用乐观锁或悲观锁

### 4. 任务重复执行

**问题**: 定时任务重复执行或执行时间过长导致重叠

**解决方案**:
- 添加任务执行状态检查
- 使用分布式锁
- 合理设置任务执行间隔
- 优化任务执行时间

## 框架优势总结

- ✅ **零配置**: 继承接口即可自动注册
- ✅ **类型安全**: 泛型支持确保类型安全
- ✅ **灵活配置**: 支持自定义chunk大小、重启策略等
- ✅ **易于测试**: 每个组件都可以独立测试
- ✅ **统一管理**: 通过REST API统一管理所有任务
- ✅ **扩展性强**: 可以轻松添加监听器、错误处理等功能
- ✅ **定时调度**: 内置定时任务支持
- ✅ **多数据源**: 同时支持关系型数据库和MongoDB
- ✅ **任务控制**: 支持启动、停止、重启等操作