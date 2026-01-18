# 异步任务队列设计

## 概述

本文档详细描述异步任务队列的设计和实现，用于处理AI分析任务。

---

## 线程池配置

### AsyncTaskConfig

```java
@Configuration
@EnableAsync
public class AsyncTaskConfig {

    @Bean(name = "analysisTaskExecutor")
    public Executor analysisTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // 核心线程数：始终保持活跃的线程数
        executor.setCorePoolSize(2);

        // 最大线程数：线程池允许的最大线程数
        executor.setMaxPoolSize(5);

        // 队列容量：等待执行的任务队列大小
        executor.setQueueCapacity(100);

        // 线程名前缀
        executor.setThreadNamePrefix("Analysis-");

        // 拒绝策略：当队列满时的处理策略
        executor.setRejectedExecutionHandler(
            new ThreadPoolExecutor.CallerRunsPolicy()
        );

        // 优雅关闭
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();
        return executor;
    }
}
```

### 线程池参数说明

| 参数 | 值 | 说明 |
|------|---|------|
| corePoolSize | 2 | 核心线程数，始终保持活跃 |
| maxPoolSize | 5 | 最大线程数，任务满时扩展到5个 |
| queueCapacity | 100 | 队列容量，最多100个任务等待 |
| keepAliveTime | 60s | 空闲线程存活时间 |
| rejectedPolicy | CallerRunsPolicy | 拒绝策略：由调用线程执行 |

---

## 任务状态管理

### 任务状态枚举

```java
public enum TaskStatus {
    PENDING,      // 等待中
    PROCESSING,   // 处理中
    COMPLETED,    // 已完成
    FAILED        // 失败
}
```

### 状态转换图

```
PENDING → PROCESSING → COMPLETED
   ↓           ↓
   └─────────→ FAILED
```

---

## 异步任务执行

### @Async注解使用

```java
@Service
public class AnalysisService {

    @Async("analysisTaskExecutor")
    public void processAnalysis(AnalysisTask task) {
        // 异步执行的代码
    }
}
```

### CompletableFuture使用

```java
public AnalysisTask submitAnalysis(String notebookId, String filePath) {
    AnalysisTask task = createTask(notebookId, filePath);

    // 异步执行
    CompletableFuture.runAsync(() -> {
        processAnalysis(task);
    }, taskExecutor);

    return task;
}
```

---

## 任务队列监控

### 队列状态查询

```java
@Service
public class TaskQueueService {

    public QueueStatus getQueueStatus() {
        ThreadPoolExecutor executor = 
            (ThreadPoolExecutor) taskExecutor;

        return QueueStatus.builder()
            .activeCount(executor.getActiveCount())
            .poolSize(executor.getPoolSize())
            .queueSize(executor.getQueue().size())
            .completedTaskCount(executor.getCompletedTaskCount())
            .taskCount(executor.getTaskCount())
            .build();
    }
}
```

---

**最后更新**: 2025-01-16
