# MongoDB 支持指南

## 概述

Spring Batch 模板框架现已支持 MongoDB，提供了完整的 MongoDB 批处理任务开发能力。

## 功能特性

- ✅ **MongoDB ItemReader**: 支持从 MongoDB 集合读取数据
- ✅ **MongoDB ItemWriter**: 支持写入数据到 MongoDB 集合
- ✅ **Repository 支持**: 集成 Spring Data MongoDB Repository
- ✅ **容错处理**: MongoDB 不可用时自动降级到模拟数据
- ✅ **灵活配置**: 支持认证、连接池等高级配置

## 环境配置

### 1. 启动 MongoDB

```bash
# 使用 Docker 启动 MongoDB
docker run -d --name mongodb -p 27017:27017 mongo:latest

# 或者使用 Docker Compose
version: '3.8'
services:
  mongodb:
    image: mongo:latest
    ports:
      - "27017:27017"
    environment:
      MONGO_INITDB_ROOT_USERNAME: admin
      MONGO_INITDB_ROOT_PASSWORD: password
```

### 2. 应用配置

在 `application.yml` 中配置 MongoDB 连接：

```yaml
spring:
  data:
    mongodb:
      # 基本连接
      uri: mongodb://localhost:27017/batch_db
      
      # 带认证的连接
      # uri: mongodb://username:password@localhost:27017/batch_db?authSource=admin
      
      # 或者分别配置
      # host: localhost
      # port: 27017
      # database: batch_db
      # username: your_username
      # password: your_password
      # authentication-database: admin
```

## 实体类定义

### 1. MongoDB 文档实体

```java
@Document(collection = "products")
public class Product {
    @Id
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private Integer stock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 构造函数、getter、setter...
}
```

### 2. Repository 接口

```java
@Repository
public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByCategory(String category);
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    @Query("{'stock': {$lt: ?0}}")
    List<Product> findLowStockProducts(Integer threshold);
    
    Page<Product> findByCategory(String category, Pageable pageable);
}
```

## 批处理任务开发

### 1. MongoDB 读取任务

```java
@Component
public class ProductSyncJob implements AbstractBatchJob<Product, ProductSummary> {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public String getJobName() {
        return "productSync";
    }

    @Override
    public ItemReader<Product> createItemReader() {
        return new MongoItemReaderBuilder<Product>()
                .name("productReader")
                .template(mongoTemplate)
                .targetType(Product.class)
                .jsonQuery("{'stock': {$gt: 0}}")  // 查询条件
                .sorts(Map.of("createdAt", Sort.Direction.ASC))
                .pageSize(100)  // 分页大小
                .build();
    }

    @Override
    public ItemProcessor<Product, ProductSummary> createItemProcessor() {
        return product -> {
            // 业务处理逻辑
            return new ProductSummary(product);
        };
    }

    @Override
    public ItemWriter<ProductSummary> createItemWriter() {
        return new MongoItemWriterBuilder<ProductSummary>()
                .template(mongoTemplate)
                .collection("product_summaries")
                .build();
    }
}
```

### 2. 复杂查询示例

```java
@Override
public ItemReader<Product> createItemReader() {
    // 复杂查询：查找特定时间范围内的低库存产品
    LocalDateTime startDate = LocalDateTime.now().minusDays(30);
    String query = String.format(
        "{'stock': {$lt: 10}, 'createdAt': {$gte: {'$date': '%s'}}, 'category': {$in: ['电子产品', '服装鞋帽']}}",
        startDate.toString()
    );
    
    return new MongoItemReaderBuilder<Product>()
            .name("lowStockProductReader")
            .template(mongoTemplate)
            .targetType(Product.class)
            .jsonQuery(query)
            .sorts(Map.of("stock", Sort.Direction.ASC, "createdAt", Sort.Direction.DESC))
            .pageSize(50)
            .build();
}
```

### 3. 自定义写入逻辑

```java
@Override
public ItemWriter<Product> createItemWriter() {
    return items -> {
        for (Product product : items) {
            // 更新现有文档
            Query query = new Query(Criteria.where("id").is(product.getId()));
            Update update = new Update()
                    .set("stock", product.getStock())
                    .set("updatedAt", LocalDateTime.now());
            
            mongoTemplate.upsert(query, update, Product.class);
            
            // 或者批量操作
            // BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, Product.class);
            // bulkOps.upsert(query, update);
            // bulkOps.execute();
        }
    };
}
```

## 高级功能

### 1. 聚合查询

```java
@Override
public ItemReader<ProductSummary> createItemReader() {
    // 使用聚合管道
    Aggregation aggregation = Aggregation.newAggregation(
        Aggregation.match(Criteria.where("stock").gt(0)),
        Aggregation.group("category")
                .sum("stock").as("totalStock")
                .avg("price").as("avgPrice")
                .count().as("productCount"),
        Aggregation.sort(Sort.Direction.DESC, "totalStock")
    );
    
    List<ProductSummary> results = mongoTemplate.aggregate(
        aggregation, "products", ProductSummary.class
    ).getMappedResults();
    
    return new ListItemReader<>(results);
}
```

### 2. 事务支持

```java
@Component
public class TransactionalProductJob implements AbstractBatchJob<Product, Product> {
    
    @Autowired
    private MongoTransactionManager transactionManager;
    
    @Override
    public ItemWriter<Product> createItemWriter() {
        return items -> {
            // 在事务中执行
            TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
            transactionTemplate.execute(status -> {
                for (Product product : items) {
                    productRepository.save(product);
                    // 其他相关操作
                }
                return null;
            });
        };
    }
}
```

### 3. 错误处理和重试

```java
@Override
public ItemProcessor<Product, Product> createItemProcessor() {
    return product -> {
        try {
            // 处理逻辑
            return processProduct(product);
        } catch (Exception e) {
            // 记录错误
            log.error("处理产品失败: {}", product.getId(), e);
            
            // 可以选择跳过或重新抛出异常
            if (isRetryableError(e)) {
                throw e; // 触发重试
            } else {
                return null; // 跳过该项
            }
        }
    };
}
```

## 性能优化

### 1. 批量操作

```java
@Override
public ItemWriter<Product> createItemWriter() {
    return items -> {
        BulkOperations bulkOps = mongoTemplate.bulkOps(
            BulkOperations.BulkMode.UNORDERED, 
            Product.class
        );
        
        for (Product product : items) {
            Query query = new Query(Criteria.where("id").is(product.getId()));
            Update update = new Update()
                    .set("stock", product.getStock())
                    .set("updatedAt", LocalDateTime.now());
            bulkOps.upsert(query, update);
        }
        
        BulkWriteResult result = bulkOps.execute();
        System.out.println("批量更新结果: " + result);
    };
}
```

### 2. 索引优化

```java
@PostConstruct
public void createIndexes() {
    // 创建复合索引
    mongoTemplate.indexOps(Product.class)
            .ensureIndex(new Index()
                    .on("category", Sort.Direction.ASC)
                    .on("createdAt", Sort.Direction.DESC)
                    .named("category_createdAt_idx"));
    
    // 创建文本索引
    mongoTemplate.indexOps(Product.class)
            .ensureIndex(new TextIndexDefinitionBuilder()
                    .onField("name")
                    .onField("description")
                    .build());
}
```

## 监控和调试

### 1. 启用 MongoDB 日志

```yaml
logging:
  level:
    org.springframework.data.mongodb: DEBUG
    org.mongodb.driver: DEBUG
```

### 2. 性能监控

```java
@Component
public class MongoMetricsJob implements AbstractBatchJob<Product, Product> {
    
    private final MeterRegistry meterRegistry;
    
    @Override
    public ItemProcessor<Product, Product> createItemProcessor() {
        return product -> {
            Timer.Sample sample = Timer.start(meterRegistry);
            try {
                Product result = processProduct(product);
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

## 故障排除

### 常见问题

1. **连接超时**
   ```yaml
   spring:
     data:
       mongodb:
         uri: mongodb://localhost:27017/batch_db?connectTimeoutMS=10000&socketTimeoutMS=10000
   ```

2. **认证失败**
   ```yaml
   spring:
     data:
       mongodb:
         uri: mongodb://username:password@localhost:27017/batch_db?authSource=admin
   ```

3. **内存不足**
   - 减小 pageSize
   - 增加 JVM 堆内存
   - 使用流式处理

### 调试技巧

1. 启用 MongoDB 慢查询日志
2. 使用 MongoDB Compass 监控查询性能
3. 检查索引使用情况
4. 监控连接池状态

## 示例项目

项目中包含完整的 MongoDB 批处理任务示例：

- `ProductSyncJob`: 产品数据同步任务
- `ProductCleanupJob`: 产品数据清理任务
- `DataInitializationService`: 测试数据初始化

运行示例：

```bash
# 启动应用
mvn spring-boot:run

# 执行 MongoDB 任务
curl -X POST http://localhost:8080/job/start/productSync
curl -X POST http://localhost:8080/job/start/productCleanup
```