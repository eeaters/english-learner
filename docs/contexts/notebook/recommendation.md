# 推荐算法详解

## 概述

本文档详细描述公开笔记本的推荐算法和策略。

---

## 推荐策略

### 首页推荐

1. **最新发布** (30%)
   - 最近7天内发布的公开笔记本
   - 按发布时间倒序

2. **热门推荐** (40%)
   - 按热度分数排序
   - 综合互动和质量指标

3. **个性化推荐** (30%)
   - 基于用户浏览历史
   - 基于用户兴趣标签
   - 基于已克隆笔记本的相似度

### Service实现

```java
@Service
public class RecommendationService {

    /**
     * 获取首页推荐的公开笔记本
     */
    public List<Notebook> getFeaturedNotebooks(String username, int limit) {
        List<Notebook> notebooks = new ArrayList<>();

        // 1. 个性化推荐（如果用户已登录）
        if (username != null) {
            notebooks.addAll(getPersonalizedRecommendations(username, limit / 2));
        }

        // 2. 热门笔记本（补充到limit数量）
        notebooks.addAll(getHotPublicNotebooks(limit - notebooks.size()));

        return notebooks;
    }

    /**
     * 个性化推荐
     */
    private List<Notebook> getPersonalizedRecommendations(String username, int limit) {
        // 获取用户浏览历史
        List<String> viewedCategories = getUserViewedCategories(username);
        List<String> clonedTags = getUserClonedTags(username);

        // 基于类别和标签推荐
        return notebookRepository
            .findByIsPublicTrueAndCategoriesInOrTagsIn(
                viewedCategories,
                clonedTags,
                PageRequest.of(0, limit)
            );
    }

    /**
     * 热门笔记本（按热度分数）
     */
    private List<Notebook> getHotPublicNotebooks(int limit) {
        return notebookRepository
            .findByIsPublicTrueOrderByHotScoreDesc(
                PageRequest.of(0, limit)
            );
    }
}
```

---

## 协同过滤推荐

### 用户-笔记本矩阵

```java
/**
 * 基于用户的协同过滤
 */
public List<Notebook> collaborativeFiltering(String username) {
    // 1. 找到相似用户（也克隆了相同笔记本的用户）
    List<String> similarUsers = findSimilarUsers(username);

    // 2. 获取相似用户克隆但当前用户未克隆的笔记本
    List<String> clonedNotebookIds = getUserClonedNotebookIds(username);
    
    return similarUsers.stream()
        .flatMap(user -> getUserClonedNotebooks(user).stream())
        .filter(nb -> !clonedNotebookIds.contains(nb.getId()))
        .distinct()
        .limit(10)
        .collect(Collectors.toList());
}
```

---

## 内容相似度推荐

### 基于标签的相似度

```java
/**
 * 计算笔记本相似度（基于标签）
 */
public double calculateSimilarity(Notebook nb1, Notebook nb2) {
    Set<String> tags1 = new HashSet<>(nb1.getTags());
    Set<String> tags2 = new HashSet<>(nb2.getTags());

    // Jaccard相似度
    Set<String> intersection = new HashSet<>(tags1);
    intersection.retainAll(tags2);

    Set<String> union = new HashSet<>(tags1);
    union.addAll(tags2);

    return union.isEmpty() ? 0 : (double) intersection.size() / union.size();
}
```

---

**最后更新**: 2025-01-16
