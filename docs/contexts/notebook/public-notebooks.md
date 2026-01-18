# 模块: 公开笔记本 (Public Notebooks)

## 目标与范围
- 覆盖公开笔记本的发现、推荐、详情与克隆
- 公开状态由笔记本所有者在笔记本模块中设置

## 用户流程
- 首页获取推荐笔记本
- 发现页筛选/排序公开笔记本
- 查看公开笔记本详情与章节预览
- 克隆到自己的笔记本库

## 业务规则
- 公开笔记本可被任何用户浏览
- 克隆会创建新的笔记本记录与文件副本
- 排序支持: 最新、最热、最多克隆、最高评分

## 数据与状态
- Notebook(公开视图): 公开状态、统计与评分字段
- NotebookView: 浏览记录与统计
- NotebookRating: 评分与评论

## 接口参考（研发）
- `GET /api/notebooks/public/featured`
- `GET /api/notebooks/public`
- `GET /api/notebooks/public/{notebookId}`
- `POST /api/notebooks/public/{notebookId}/clone`

## 页面与入口
- `NotebookListPage` (首页推荐)
- `DiscoverPage` (发现页)
- `PublicNotebookDetailPage`

## 权限与角色
- 浏览与详情无需登录
- 克隆需要登录

## 用户场景
- 首页查看推荐公开笔记本
- 发现页筛选与排序
- 查看详情并克隆到自己的库

## 验收标准
- 公开内容可匿名浏览
- 克隆需登录且生成新笔记本
- 排序规则可用（最新/最热等）

## 依赖与关联模块
- `docs/contexts/notebook/notebook.md`
- `docs/contexts/notebook/social.md`
- `docs/contexts/notebook/hot-score.md`
