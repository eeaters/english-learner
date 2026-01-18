# 热度分数算法详解

## 概述

本文档详细描述公开笔记本热度分数的计算算法和优化策略。

---

## 版本说明

### MVP简化版本（当前使用）

**适用场景**: 项目初期，用户量少，数据积累不足时

**公式**:
```
热度分数 = 点赞×1 + 收藏×3 + 克隆×5 + 浏览×0.1
```

**权重说明**:
- 克隆(5分)：最有价值的认可，代表用户愿意完整复制内容
- 收藏(3分)：表示用户喜欢，愿意保存
- 点赞(1分)：简单认可，门槛最低
- 浏览(0.1分)：基础指标，权重最低

**优点**:
- ✅ 计算简单，易于理解和调试
- ✅ 适合小规模社区
- ✅ 避免过度优化

**升级时机**: 当公开笔记本数量 > 100，且日均互动 > 50次时

---

### 完整版本（后续优化）

**适用场景**: 用户量增长后，需要更精细的排序

**公式**:
```
热度分数 = (互动分数 + 质量分数) × 时间衰减 × (1 + 质量加成)
```

### 分数组成

#### 1. 互动分数 (100分)

| 因素 | 权重 | 说明 |
|------|------|------|
| 克隆数量 | 50分 | 克隆代表最有价值的认可 |
| 收藏数量 | 30分 | 收藏表示用户喜欢 |
| 点赞数量 | 15分 | 点赞表示简单认可 |
| 浏览数量 | 5分 | 浏览是基础指标 |

#### 2. 质量分数 (40分)

| 因子 | 权重 | 说明 |
|------|------|------|
| 平均评分 | 20分 | 用户直接评价 (评分1-5 × 4) |
| 完成度 | 10分 | 内容完整性 (完成率0-1 × 10) |
| 内容丰富度 | 10分 | 章节数量 (最多10分) |

#### 3. 时间衰减

```
时间衰减 = 1 / (1 + 天数^2 × 0.001)
```

- 1天内：1.0
- 7天内：0.95
- 30天内：0.53
- 90天内：0.11

#### 4. 质量加成

| 特性 | 加成 |
|------|------|
| 有完整章节结构 | +10% |
| 有学习题库 | +10% |
| 有音频资源 | +5% |
| 封面精美 | +5% |

---

## 实现代码

### MVP版本实现

```java
@Service
public class HotScoreService {

    /**
     * 计算笔记本的热度分数（MVP简化版本）
     */
    public double calculateHotScore(Notebook notebook) {
        // 简化公式：热度 = 点赞×1 + 收藏×3 + 克隆×5 + 浏览×0.1
        double hotScore =
            (notebook.getLikeCount() ?? 0) * 1.0 +
            (notebook.getFavoriteCount() ?? 0) * 3.0 +
            (notebook.getCloneCount() ?? 0) * 5.0 +
            (notebook.getViewCount() ?? 0) * 0.1;

        return Math.round(hotScore * 100) / 100.0;
    }

    /**
     * 定时更新所有热度分数
     */
    @Scheduled(cron = "0 */10 * * * *")  // 每10分钟执行一次
    public void updateAllHotScores() {
        List<Notebook> notebooks = notebookRepository.findAllByIsPublicTrue();

        for (Notebook notebook : notebooks) {
            double hotScore = calculateHotScore(notebook);
            notebook.setHotScore(hotScore);
            notebook.setHotScoreUpdatedAt(LocalDateTime.now());
        }

        notebookRepository.saveAll(notebooks);
    }
}
```

### 完整版本实现（升级时使用）

```java
@Service
public class HotScoreService {

    /**
     * 计算笔记本的热度权重分数
     */
    public double calculateHotScore(Notebook notebook) {
        // 1. 基础互动分数 (100分)
        double interactionScore =
            (notebook.getCloneCount() ?? 0) * 50.0 +
            (notebook.getFavoriteCount() ?? 0) * 30.0 +
            (notebook.getLikeCount() ?? 0) * 15.0 +
            (notebook.getViewCount() ?? 0) * 5.0;

        // 2. 质量分数 (40分)
        double qualityScore = 0;
        if (notebook.getAverageRating() != null) {
            qualityScore += notebook.getAverageRating() * 4.0;
        }
        if (notebook.getCompletionRate() != null) {
            qualityScore += notebook.getCompletionRate() * 10.0;
        }
        if (notebook.getChapterCount() != null) {
            double richness = Math.min(notebook.getChapterCount() / 10.0, 1.0);
            qualityScore += richness * 10.0;
        }

        // 3. 时间衰减因子
        double timeDecay = calculateTimeDecay(notebook.getCreatedAt());

        // 4. 质量加成
        double qualityBonus = calculateQualityBonus(notebook);

        // 5. 综合计算
        double hotScore = (interactionScore + qualityScore) * timeDecay * (1 + qualityBonus);

        return Math.round(hotScore * 100) / 100.0;
    }

    /**
     * 计算时间衰减因子
     */
    private double calculateTimeDecay(LocalDateTime createdAt) {
        long daysSinceCreation = ChronoUnit.DAYS.between(createdAt, LocalDateTime.now());
        return 1.0 / (1.0 + Math.pow(daysSinceCreation, 2) * 0.001);
    }

    /**
     * 计算质量加成
     */
    private double calculateQualityBonus(Notebook notebook) {
        double bonus = 0.0;

        if (Boolean.TRUE.equals(notebook.getHasChapterStructure())) {
            bonus += 0.10;
        }
        if (Boolean.TRUE.equals(notebook.getHasQuizBank())) {
            bonus += 0.10;
        }
        if (Boolean.TRUE.equals(notebook.getHasAudioResources())) {
            bonus += 0.05;
        }

        return bonus;
    }

    /**
     * 定时更新所有热度分数
     */
    @Scheduled(cron = "0 */10 * * * *")  // 每10分钟执行一次
    public void updateAllHotScores() {
        List<Notebook> notebooks = notebookRepository.findAllByIsPublicTrue();

        for (Notebook notebook : notebooks) {
            double hotScore = calculateHotScore(notebook);
            notebook.setHotScore(hotScore);
            notebook.setHotScoreUpdatedAt(LocalDateTime.now());
        }

        notebookRepository.saveAll(notebooks);
    }
}
```

---

## 防刷机制

### 频率限制

```java
/**
 * 检查用户是否在短时间内频繁操作
 */
public boolean isSpamming(String username, String notebookId, InteractionType type) {
    // 1分钟内同一操作只能1次
    LocalDateTime oneMinuteAgo = LocalDateTime.now().minusMinutes(1);

    long count = interactionRepository.countByUsernameAndNotebookIdAndTypeAndCreatedAtAfter(
        username, notebookId, type, oneMinuteAgo
    );

    return count > 0;
}
```

---

## 监控指标

### 关键指标

- 平均热度分数
- 热度分数分布
- 时间衰减效果
- 各类互动占比
- 权重配置合理性

### 定期评估

```java
@Scheduled(cron = "0 0 2 * * *")  // 每天凌晨2点
public void evaluateWeightSystem() {
    // 1. 统计各类互动数量
    InteractionStats stats = calculateInteractionStats();

    // 2. 分析权重效果
    WeightEffectReport report = analyzeWeightEffect(stats);

    // 3. 生成优化建议
    List<String> suggestions = generateOptimizationSuggestions(report);

    log.info("权重系统评估报告: {}", report);
}
```

---

**最后更新**: 2025-01-16
