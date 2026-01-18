# 模块: 社交互动 (Social)

## 目标与范围
- 覆盖点赞、收藏、评分、浏览统计与热度排行榜
- 热度算法详见 `docs/contexts/notebook/hot-score.md`

## 用户流程
- 用户在公开笔记本上点赞/收藏/评分
- 浏览时记录浏览次数
- 列表页按热度等指标排序

## 业务规则
- 评分范围1-5星，可附评论
- 防刷: 同一用户1分钟内同一操作仅允许1次
- 互动数据用于热度与推荐

## 数据与状态
- NotebookRating: notebookId, userId, rating, comment, createdAt
- UserInteraction: userId, notebookId, type(like/favorite), createdAt
- NotebookView: notebookId, userId/ip, viewedAt

## 接口参考（研发）
- `POST /api/notebooks/{notebookId}/like`
- `POST /api/notebooks/{notebookId}/favorite`
- `POST /api/notebooks/{notebookId}/rating`
- `POST /api/notebooks/{notebookId}/view`
- `GET /api/notebooks/public/hot`

## 页面与入口
- `PublicNotebookDetailPage`
- `DiscoverPage`

## 权限与角色
- 点赞/收藏/评分需要登录
- 浏览记录无需登录
- 热度榜单可公开访问

## 用户场景
- 对公开笔记本点赞/收藏/评分
- 浏览记录计入统计
- 查看热度榜单

## 验收标准
- 评分范围1-5，超出拒绝
- 1分钟内同类操作仅一次
- 热度榜单可公开访问

## 依赖与关联模块
- `docs/contexts/notebook/public-notebooks.md`
- `docs/contexts/notebook/hot-score.md`
