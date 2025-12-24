# API 接口文档

## 任务管理接口

### 基础路径
所有任务管理接口的基础路径为：`/job`

### 1. 获取所有任务

**接口**: `GET /job/jobs`

**描述**: 获取所有已注册的批处理任务列表

**响应示例**:
```json
{
  "success": true,
  "message": "获取任务列表成功",
  "data": {
    "productCleanup": "productCleanup",
    "hourlyReport": "hourlyReport",
    "scheduledDataSync": "scheduledDataSync",
    "slowTestJob": "slowTestJob",
    "userDataSync": "userDataSync",
    "productSync": "productSync",
    "sampleDataSync": "sampleDataSync"
  }
}
```

### 2. 启动任务

**接口**: `POST /job/start/{jobName}`

**描述**: 启动指定的批处理任务，支持自定义参数

**路径参数**:
- `jobName`: 任务名称

**请求体** (可选):
```json
{
  "param1": "value1",
  "param2": "value2"
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "任务启动成功",
  "data": {
    "executionId": 123,
    "status": "STARTED",
    "startTime": "2025-12-23T17:00:00"
  }
}
```

### 3. 停止任务

**接口**: `POST /job/stop/{jobName}`

**描述**: 停止指定任务的所有正在运行的实例

**路径参数**:
- `jobName`: 任务名称

**响应示例**:
```json
{
  "success": true,
  "message": "任务停止成功",
  "data": {
    "stoppedExecutions": [123, 124],
    "stoppedCount": 2,
    "errors": []
  }
}
```

### 4. 停止特定执行实例

**接口**: `POST /job/stop/execution/{executionId}`

**描述**: 停止指定执行ID的任务实例

**路径参数**:
- `executionId`: 任务执行ID

**响应示例**:
```json
{
  "success": true,
  "message": "任务执行停止成功",
  "data": {
    "stoppedExecutions": [123],
    "stoppedCount": 1,
    "errors": []
  }
}
```

### 5. 获取任务状态

**接口**: `GET /job/status/{jobName}`

**描述**: 获取指定任务的运行状态和执行历史

**路径参数**:
- `jobName`: 任务名称

**响应示例**:
```json
{
  "success": true,
  "message": "获取状态成功",
  "data": {
    "jobName": "sampleDataSync",
    "isRunning": false,
    "runningExecutions": [],
    "runningCount": 0,
    "recentExecutions": [
      {
        "executionId": 123,
        "status": "COMPLETED",
        "startTime": "2025-12-23T16:00:00",
        "endTime": "2025-12-23T16:05:00",
        "exitCode": "COMPLETED",
        "isRunning": false
      }
    ]
  }
}
```

### 6. 获取正在运行的任务

**接口**: `GET /job/running`

**描述**: 获取所有正在运行的任务

**响应示例**:
```json
{
  "success": true,
  "message": "获取正在运行的任务成功",
  "data": {
    "runningJobs": {
      "slowTestJob": [125, 126]
    },
    "totalRunningJobs": 1
  }
}
```

### 7. 停止所有任务

**接口**: `POST /job/stop/all`

**描述**: 强制停止所有正在运行的任务

**响应示例**:
```json
{
  "success": true,
  "message": "批量停止任务完成",
  "data": {
    "stoppedJobs": {
      "slowTestJob": [125, 126]
    },
    "stoppedJobCount": 1,
    "errors": []
  }
}
```

### 8. 重启任务

**接口**: `POST /job/restart/{jobName}`

**描述**: 重启任务（先停止再启动）

**路径参数**:
- `jobName`: 任务名称

**请求体** (可选):
```json
{
  "param1": "value1",
  "param2": "value2"
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "任务启动成功",
  "data": {
    "stopResult": {
      "stoppedExecutions": [123],
      "stoppedCount": 1,
      "errors": []
    },
    "newExecutionId": 124,
    "status": "STARTED"
  }
}
```

### 9. 获取任务执行历史

**接口**: `GET /job/history/{jobName}`

**描述**: 获取指定任务的执行历史记录

**路径参数**:
- `jobName`: 任务名称

**查询参数**:
- `page`: 页码，默认0
- `size`: 每页大小，默认20

**响应示例**:
```json
{
  "success": true,
  "message": "获取状态成功",
  "data": {
    "jobName": "sampleDataSync",
    "isRunning": false,
    "runningExecutions": [],
    "runningCount": 0,
    "recentExecutions": [
      {
        "executionId": 123,
        "status": "COMPLETED",
        "startTime": "2025-12-23T16:00:00",
        "endTime": "2025-12-23T16:05:00",
        "exitCode": "COMPLETED",
        "isRunning": false
      }
    ]
  }
}
```

### 10. 获取任务锁状态

**接口**: `GET /job/lock/{jobName}`

**描述**: 检查指定任务是否被锁定（用于并发控制）

**路径参数**:
- `jobName`: 任务名称

**响应示例**:
```json
{
  "success": true,
  "message": "获取锁状态成功",
  "data": {
    "jobName": "sampleDataSync",
    "isLocked": true,
    "lockHolder": "550e8400-e29b-41d4-a716-446655440000"
  }
}
```

### 11. 强制释放任务锁

**接口**: `POST /job/lock/release/{jobName}`

**描述**: 强制释放指定任务的锁（管理员操作）

**路径参数**:
- `jobName`: 任务名称

**响应示例**:
```json
{
  "success": true,
  "message": "任务锁已释放"
}
```

## 定时任务接口

### 基础路径
所有定时任务接口的基础路径为：`/schedule`

### 1. 获取所有任务的定时配置

**接口**: `GET /schedule/jobs`

**描述**: 获取所有任务的定时任务配置信息

**响应示例**:
```json
{
  "success": true,
  "message": "获取定时任务配置成功",
  "data": {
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
}
```

### 2. 获取启用定时任务的任务

**接口**: `GET /schedule/enabled`

**描述**: 获取所有启用了定时任务的任务

**响应示例**:
```json
{
  "success": true,
  "message": "获取启用的定时任务成功",
  "data": {
    "scheduledDataSync": {
      "jobName": "scheduledDataSync",
      "scheduleEnabled": true,
      "cronExpression": "0 0 3 * * ?",
      "timeZone": "Asia/Shanghai",
      "description": "定时数据同步任务 - 每天凌晨3点执行数据同步",
      "nextExecutionTime": "2025-12-24T03:00:00+08:00"
    }
  }
}
```

### 3. 获取定时任务统计信息

**接口**: `GET /schedule/stats`

**描述**: 获取定时任务的统计信息

**响应示例**:
```json
{
  "success": true,
  "message": "获取定时任务统计成功",
  "data": {
    "totalJobs": 7,
    "scheduledJobs": 3,
    "unscheduledJobs": 4,
    "currentTime": "2025-12-23T17:00:00"
  }
}
```

### 4. 获取指定任务的定时配置

**接口**: `GET /schedule/job/{jobName}`

**描述**: 获取指定任务的定时配置详情

**路径参数**:
- `jobName`: 任务名称

**响应示例**:
```json
{
  "success": true,
  "message": "获取任务定时配置成功",
  "data": {
    "jobName": "scheduledDataSync",
    "scheduleEnabled": true,
    "cronExpression": "0 0 3 * * ?",
    "timeZone": "Asia/Shanghai",
    "description": "定时数据同步任务 - 每天凌晨3点执行数据同步",
    "nextExecutionTime": "2025-12-24T03:00:00+08:00"
  }
}
```

## 错误响应格式

当请求失败时，API会返回以下格式的错误响应：

```json
{
  "success": false,
  "message": "错误描述信息",
  "errorCode": "ERROR_CODE"
}
```

## 统一响应格式

所有API接口都使用统一的响应格式：

### 成功响应
```json
{
  "success": true,
  "message": "操作成功描述",
  "data": {
    // 具体的响应数据
  }
}
```

### 失败响应
```json
{
  "success": false,
  "message": "错误描述信息",
  "errorCode": "ERROR_CODE"  // 可选
}
```

### 任务被拒绝响应（并发控制）
```json
{
  "success": false,
  "message": "任务 xxx 正在执行中，当前执行ID: xxx",
  "errorCode": "JOB_REJECTED"
}
```

## 状态码说明

- `200 OK`: 请求成功
- `400 Bad Request`: 请求参数错误
- `404 Not Found`: 资源不存在
- `500 Internal Server Error`: 服务器内部错误

## 使用示例

### 使用 curl 命令

```bash
# 获取所有任务
curl http://localhost:8080/job/jobs

# 启动任务
curl -X POST http://localhost:8080/job/start/sampleDataSync

# 带参数启动任务
curl -X POST http://localhost:8080/job/start/sampleDataSync \
  -H "Content-Type: application/json" \
  -d '{"param1": "value1"}'

# 停止任务
curl -X POST http://localhost:8080/job/stop/sampleDataSync

# 查看任务状态
curl http://localhost:8080/job/status/sampleDataSync

# 查看定时任务配置
curl http://localhost:8080/schedule/jobs
```

### 使用 JavaScript (fetch)

```javascript
// 获取所有任务
fetch('/job/jobs')
  .then(response => response.json())
  .then(result => {
    if (result.success) {
      console.log('任务列表:', result.data);
    } else {
      console.error('获取失败:', result.message);
    }
  });

// 启动任务
fetch('/job/start/sampleDataSync', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    param1: 'value1',
    param2: 'value2'
  })
})
.then(response => response.json())
.then(result => {
  if (result.success) {
    console.log('任务启动成功:', result.data);
  } else {
    console.error('启动失败:', result.message);
  }
});

// 停止任务
fetch('/job/stop/sampleDataSync', {
  method: 'POST'
})
.then(response => response.json())
.then(result => {
  if (result.success) {
    console.log('任务停止成功:', result.data);
  } else {
    console.error('停止失败:', result.message);
  }
});
```

### 使用 Java (RestTemplate)

```java
@Service
public class BatchJobClient {
    
    private final RestTemplate restTemplate;
    private final String baseUrl = "http://localhost:8080";
    
    public ApiResponse<Map<String, String>> getAllJobs() {
        return restTemplate.getForObject(baseUrl + "/job/jobs", ApiResponse.class);
    }
    
    public ApiResponse<JobExecutionResponse> startJob(String jobName, Map<String, String> parameters) {
        return restTemplate.postForObject(
            baseUrl + "/job/start/" + jobName, 
            parameters, 
            ApiResponse.class
        );
    }
    
    public ApiResponse<JobStopResponse> stopJob(String jobName) {
        return restTemplate.postForObject(
            baseUrl + "/job/stop/" + jobName, 
            null, 
            ApiResponse.class
        );
    }
    
    public ApiResponse<JobStatusResponse> getJobStatus(String jobName) {
        return restTemplate.getForObject(
            baseUrl + "/job/status/" + jobName, 
            ApiResponse.class
        );
    }
}
```

## 注意事项

1. **任务名称唯一性**: 确保每个任务的名称在系统中是唯一的
2. **参数格式**: 启动任务时的参数必须是字符串键值对
3. **异步执行**: 任务启动后是异步执行的，需要通过状态接口查看执行结果
4. **资源管理**: 长时间运行的任务可能占用系统资源，建议合理控制并发数量
5. **错误处理**: 客户端应该妥善处理API返回的错误信息
6. **并发控制**: 配置了 `SINGLE_INSTANCE_REJECT` 或 `SINGLE_INSTANCE_WAIT` 模式的任务，在已有实例运行时会拒绝新的执行请求

## 并发控制

### 并发模式

任务支持三种并发模式：

| 模式 | 说明 |
|------|------|
| `ALLOW_MULTIPLE` | 允许多个实例同时执行（默认） |
| `SINGLE_INSTANCE_REJECT` | 只允许一个实例执行，后续请求会被拒绝 |
| `SINGLE_INSTANCE_WAIT` | 只允许一个实例执行，后续请求会等待（排队） |

### 配置示例

在任务类中重写 `getConcurrencyMode()` 方法：

```java
@Component
public class MyBatchJob implements AbstractBatchJob<String, String> {
    
    @Override
    public String getJobName() {
        return "myBatchJob";
    }
    
    // 配置为单实例模式，拒绝并发请求
    @Override
    public ConcurrencyMode getConcurrencyMode() {
        return ConcurrencyMode.SINGLE_INSTANCE_REJECT;
    }
    
    // 锁超时时间（毫秒），默认1小时
    @Override
    public long getLockTimeoutMs() {
        return 3600000L;
    }
    
    // 等待超时时间（毫秒），仅 SINGLE_INSTANCE_WAIT 模式有效
    @Override
    public long getWaitTimeoutMs() {
        return 30000L;
    }
    
    // ... 其他方法实现
}
```

### 分布式锁扩展

默认使用本地锁（`LocalJobLockStrategy`），仅适用于单机环境。

分布式环境下，需要实现 `JobLockStrategy` 接口，使用 Redis 等分布式锁：

```java
@Component
@Primary  // 覆盖默认实现
public class RedisJobLockStrategy implements JobLockStrategy {
    
    @Resource
    private StringRedisTemplate redisTemplate;
    
    @Override
    public boolean tryLock(String jobName, String executionId, long timeoutMs) {
        String lockKey = "batch:job:lock:" + jobName;
        return Boolean.TRUE.equals(
            redisTemplate.opsForValue().setIfAbsent(lockKey, executionId, timeoutMs, TimeUnit.MILLISECONDS)
        );
    }
    
    // ... 其他方法实现
}
```

参考示例文件：`src/main/java/com/aoaojiao/batch/lock/RedisJobLockStrategy.java.example`