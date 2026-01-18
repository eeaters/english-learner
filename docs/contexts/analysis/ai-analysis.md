# AI内容分析技术方案

## 概述

本文档详细描述AI内容分析模块的技术实现，包括异步任务队列、Claude Code集成、Prompt工程和错误处理策略。

---

## 架构设计

### 系统架构图

```
┌─────────────────────────────────────────────────────────┐
│                    用户上传文件                            │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│              NotebookController                          │
│  - 接收文件上传请求                                        │
│  - 创建分析任务                                           │
│  - 返回任务ID                                             │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│              AsyncTaskQueue                             │
│  - 任务队列管理                                           │
│  - 线程池控制                                             │
│  - 任务状态跟踪                                           │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│           AnalysisService (异步)                         │
│  - 读取文件内容                                           │
│  - 调用Claude Code API                                    │
│  - 解析分析结果                                           │
│  - 保存到数据库                                           │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│              ClaudeCodeClient                            │
│  - 文件传输                                               │
│  - Prompt构建                                            │
│  - 响应解析                                              │
└─────────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│              Claude Code服务器                            │
│  - 文件解析                                               │
│  - 内容分析                                               │
│  - 章节拆解                                               │
│  - 题库生成                                               │
└─────────────────────────────────────────────────────────┘
```

---

## 异步任务队列

### AsyncTaskConfig配置

```java
@Configuration
@EnableAsync
public class AsyncTaskConfig {

    @Bean(name = "analysisTaskExecutor")
    public Executor analysisTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // 核心线程数
        executor.setCorePoolSize(2);

        // 最大线程数
        executor.setMaxPoolSize(5);

        // 队列容量
        executor.setQueueCapacity(100);

        // 线程名前缀
        executor.setThreadNamePrefix("Analysis-");

        // 拒绝策略：由调用线程执行
        executor.setRejectedExecutionHandler(
            new ThreadPoolExecutor.CallerRunsPolicy()
        );

        // 等待所有任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();
        return executor;
    }
}
```

### AnalysisService异步处理

```java
@Service
public class AnalysisService {

    @Autowired
    @Qualifier("analysisTaskExecutor")
    private Executor taskExecutor;

    @Autowired
    private ClaudeCodeClient claudeCodeClient;

    @Autowired
    private AnalysisTaskRepository taskRepository;

    /**
     * 提交分析任务
     */
    public AnalysisTask submitAnalysis(String notebookId, String filePath) {
        // 1. 创建任务记录
        AnalysisTask task = new AnalysisTask();
        task.setNotebookId(notebookId);
        task.setFilePath(filePath);
        task.setStatus(TaskStatus.PENDING);
        task.setProgress(0);
        taskRepository.save(task);

        // 2. 异步执行分析
        CompletableFuture.runAsync(() -> {
            processAnalysis(task);
        }, taskExecutor);

        return task;
    }

    /**
     * 处理分析任务（异步执行）
     */
    @Async("analysisTaskExecutor")
    private void processAnalysis(AnalysisTask task) {
        try {
            // 更新状态为处理中
            task.setStatus(TaskStatus.PROCESSING);
            task.setStartedAt(LocalDateTime.now());
            task.setCurrentStep("准备文件");
            task.setProgress(10);
            taskRepository.save(task);

            // 调用Claude Code API
            task.setCurrentStep("AI分析中...");
            task.setProgress(30);
            ClaudeCodeResponse response = claudeCodeClient.submitAnalysisTask(
                task.getFilePath(),
                task.getOriginalFilename()
            );

            // 解析结果
            task.setProgress(70);
            task.setCurrentStep("解析结果...");
            AnalysisResult result = parseAnalysisResult(response);

            // 保存到数据库
            task.setProgress(90);
            task.setCurrentStep("保存数据...");
            saveAnalysisResult(task.getNotebookId(), result);

            // 更新状态为完成
            task.setStatus(TaskStatus.COMPLETED);
            task.setProgress(100);
            task.setCurrentStep("完成");
            task.setCompletedAt(LocalDateTime.now());
            task.setResult(result);
            taskRepository.save(task);

        } catch (Exception e) {
            // 处理失败
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            taskRepository.save(task);
        }
    }

    /**
     * 解析Claude Code返回的JSON结果
     */
    private AnalysisResult parseAnalysisResult(ClaudeCodeResponse response) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.getContent(), AnalysisResult.class);
    }

    /**
     * 保存分析结果到数据库
     */
    private void saveAnalysisResult(String notebookId, AnalysisResult result) {
        for (Chapter chapter : result.getChapters()) {
            chapter.setNotebookId(notebookId);
            chapterRepository.save(chapter);
        }
    }
}
```

---

## Claude Code集成

### Claude Code Prompt模板

```java
public class ClaudeCodePrompts {

    /**
     * 文件分析主Prompt
     */
    public static final String FILE_ANALYSIS_PROMPT = """
你是一个专业的英语教育内容分析师。请分析上传的文件，并按照以下JSON格式返回分析结果：

```json
{
  "summary": "全文总结（100-200字）",
  "keyTopics": ["主题1", "主题2", "主题3"],
  "difficultyLevel": 3,
  "chapters": [
    {
      "order": 1,
      "title": "章节标题",
      "summary": "章节总结（50-100字）",
      "keyPoints": ["要点1", "要点2", "要点3"],
      "difficultyLevel": 2,
      "estimatedTimeMinutes": 30,
      "sentences": [
        {
          "sentenceEn": "英文句子原文",
          "sentenceCn": "中文翻译",
          "context": "上下文（可选）",
          "difficultyLevel": 2,
          "vocabulary": ["重点词1", "重点词2"],
          "grammar": ["语法要点（可选）"],
          "tags": ["日常用语", "商务"]
        }
      ],
      "quizzes": [
        {
          "type": "FILL_BLANK",
          "questionEn": "填空题的英文描述",
          "questionCn": "填空题的中文描述",
          "correctAnswer": "正确答案",
          "options": ["选项A", "选项B", "选项C", "选项D"],
          "explanation": "解析",
          "difficultyLevel": 2
        }
      ]
    }
  ]
}
```

**要求**：
1. 识别文件中的章节结构，如果没有明显章节，则按主题划分
2. 每个章节提取5-10个适合学习的句子
3. 句子难度评级：1（简单）到5（困难）
4. 每个章节生成5-8道题目，题型包括填空、翻译、选择题
5. 重点词汇和语法要点要准确
6. 只返回JSON，不要其他文字
""";
}
```

### ClaudeCodeClient实现

```java
@Service
public class ClaudeCodeClient {

    @Value("${claude.code.api-url}")
    private String API_URL;

    private final RestTemplate restTemplate;

    /**
     * 提交文件分析任务
     */
    public ClaudeCodeResponse submitAnalysisTask(String filePath, String fileName) {
        // 1. 读取文件内容
        String fileContent = readFileContent(filePath);

        // 2. 构建请求
        ClaudeCodeRequest request = ClaudeCodeRequest.builder()
            .prompt(FILE_ANALYSIS_PROMPT)
            .fileContent(fileContent)
            .fileName(fileName)
            .build();

        // 3. 调用Claude Code API
        return restTemplate.postForObject(
            API_URL + "/analyze",
            request,
            ClaudeCodeResponse.class
        );
    }

    /**
     * 读取文件内容
     */
    private String readFileContent(String filePath) {
        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
            new FileReader(filePath, StandardCharsets.UTF_8))) {

            char[] buffer = new char[8192];
            int charsRead;

            while ((charsRead = reader.read(buffer)) != -1) {
                content.append(buffer, 0, charsRead);
            }
        } catch (IOException e) {
            throw new RuntimeException("文件读取失败", e);
        }

        return content.toString();
    }
}
```

---

## 任务队列管理

### TaskQueueService

```java
@Service
public class TaskQueueService {

    @Autowired
    private AnalysisTaskRepository taskRepository;

    /**
     * 获取队列状态
     */
    public QueueStatus getQueueStatus() {
        long pendingCount = taskRepository.countByStatus(TaskStatus.PENDING);
        long processingCount = taskRepository.countByStatus(TaskStatus.PROCESSING);

        return QueueStatus.builder()
            .pendingTasks((int) pendingCount)
            .processingTasks((int) processingCount)
            .totalCapacity(100)
            .availableSlots(100 - (int)(pendingCount + processingCount))
            .build();
    }

    /**
     * 取消任务
     */
    public boolean cancelTask(String taskId) {
        AnalysisTask task = taskRepository.findById(taskId).orElse(null);

        if (task != null && task.getStatus() == TaskStatus.PENDING) {
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage("用户取消");
            taskRepository.save(task);
            return true;
        }

        return false;
    }

    /**
     * 重试失败的任务
     */
    public AnalysisTask retryTask(String taskId) {
        AnalysisTask task = taskRepository.findById(taskId).orElse(null);

        if (task != null && task.getStatus() == TaskStatus.FAILED) {
            // 重置任务状态
            task.setStatus(TaskStatus.PENDING);
            task.setProgress(0);
            task.setErrorMessage(null);
            taskRepository.save(task);

            // 重新提交
            return submitAnalysis(task.getNotebookId(), task.getFilePath());
        }

        return null;
    }
}
```

---

## 错误处理

### 错误类型

1. **文件读取失败**
   - 文件不存在
   - 文件格式不支持
   - 文件损坏

2. **Claude Code调用失败**
   - API不可用
   - 超时
   - 返回格式错误

3. **解析失败**
   - JSON格式错误
   - 缺少必需字段

### 错误处理策略

```java
try {
    // 调用Claude Code
    ClaudeCodeResponse response = claudeCodeClient.submitAnalysisTask(...);

} catch (FileNotFoundException e) {
    // 文件不存在
    task.setStatus(TaskStatus.FAILED);
    task.setErrorMessage("文件不存在");

} catch (HttpServerErrorException e) {
    // Claude Code服务错误
    task.setStatus(TaskStatus.FAILED);
    task.setErrorMessage("AI分析服务暂时不可用，请稍后重试");

} catch (JsonProcessingException e) {
    // JSON解析错误
    task.setStatus(TaskStatus.FAILED);
    task.setErrorMessage("分析结果格式错误");

} catch (Exception e) {
    // 其他错误
    task.setStatus(TaskStatus.FAILED);
    task.setErrorMessage("分析失败：" + e.getMessage());
}
```

---

## 性能优化

### 1. 文件读取优化

```java
// 使用缓冲读取大文件
public String readFileWithBuffer(String filePath) {
    StringBuilder content = new StringBuilder();

    try (BufferedReader reader = new BufferedReader(
        new FileReader(filePath, StandardCharsets.UTF_8))) {

        char[] buffer = new char[8192];
        int charsRead;

        while ((charsRead = reader.read(buffer)) != -1) {
            content.append(buffer, 0, charsRead);
        }
    }

    return content.toString();
}
```

### 2. 批量保存

```java
// 使用MongoDB的批量插入提高性能
public void batchSaveChapters(List<Chapter> chapters) {
    mongoTemplate.insertAll(chapters);
}
```

### 3. 结果缓存

```java
@Cacheable(value = "analysisResults", key = "#taskId")
public AnalysisResult getCachedResult(String taskId) {
    return taskRepository.findById(taskId)
        .map(AnalysisTask::getResult)
        .orElse(null);
}
```

---

## 监控和日志

### 关键指标

- 任务提交成功率
- 平均处理时间
- 队列等待时间
- Claude Code响应时间
- 任务失败率

### 日志记录

```java
@Slf4j
@Service
public class AnalysisService {

    public void processAnalysis(AnalysisTask task) {
        log.info("任务开始: taskId={}, file={}",
            task.getId(), task.getOriginalFilename());

        long startTime = System.currentTimeMillis();

        try {
            // 处理逻辑

            long duration = System.currentTimeMillis() - startTime;
            log.info("任务完成: taskId={}, 耗时={}ms",
                task.getId(), duration);

        } catch (Exception e) {
            log.error("任务失败: taskId={}, error={}",
                task.getId(), e.getMessage(), e);
        }
    }
}
```

---

## 配置文件

### application.yml

```yaml
# Claude Code配置
claude:
  code:
    api-url: http://localhost:8000/api  # Claude Code服务地址
    timeout: 300000                       # 5分钟超时
    max-retries: 3                        # 最大重试次数

# 异步任务配置
async:
  executor:
    core-pool-size: 2
    max-pool-size: 5
    queue-capacity: 100
    thread-name-prefix: Analysis-

# 文件处理配置
file:
  analysis:
    max-size: 52428800     # 50MB
    chunk-size: 8192        # 8KB缓冲
```

---

**最后更新**: 2025-01-16
