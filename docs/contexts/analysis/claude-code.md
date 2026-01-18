# Claude Code集成指南

## 概述

本文档描述如何集成Claude Code进行AI内容分析。

---

## API接口

### 基础配置

```yaml
claude:
  code:
    api-url: http://localhost:8000/api
    timeout: 300000
    max-retries: 3
```

### 请求格式

```json
{
  "taskId": "task_123",
  "fileContent": "Base64编码的文件内容",
  "fileName": "document.pdf",
  "prompt": "分析指令..."
}
```

### 响应格式

```json
{
  "taskId": "task_123",
  "status": "COMPLETED",
  "content": "{JSON格式的分析结果}",
  "error": null
}
```

---

## Prompt工程

### 文件分析Prompt

```java
public static final String FILE_ANALYSIS_PROMPT = """
你是一个专业的英语教育内容分析师。请分析上传的文件...

**要求**：
1. 识别章节结构
2. 提取5-10个学习句子/章节
3. 难度评级1-5
4. 生成5-8道题目
5. 只返回JSON格式
""";
```

---

## 错误处理

### 超时处理

```java
try {
    response = restTemplate.postForObject(url, request, Response.class);
} catch (RestClientException e) {
    if (e instanceof ResourceAccessException) {
        // 超时处理
        throw new AnalysisTimeoutException();
    }
}
```

---

**最后更新**: 2025-01-16
