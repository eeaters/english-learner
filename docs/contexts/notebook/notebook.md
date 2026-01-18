# 模块: 笔记本 (Notebook)

## 目标与范围
- 覆盖笔记本创建、编辑、删除、上传文件、分享/公开与克隆
- 公开浏览与社交互动见 `docs/contexts/notebook/public-notebooks.md` 与 `docs/contexts/notebook/social.md`

## 用户流程
- 创建笔记本 -> 上传文件 -> 触发AI分析
- 编辑笔记本信息（标题/描述/标签/封面/公开状态）
- 删除笔记本（只删除自己的记录与文件副本）
- 克隆笔记本（生成新的笔记本与文件副本）

## 业务规则
- 标题1-100字符，描述<=500字符，标签<=5个
- MVP限制: 每用户最多5个笔记本
- 每个笔记本仅允许一个文件，上传新文件创建新副本
- 文件格式: PDF/Word，大小<=10MB
- 上传后自动触发AI分析
- 删除规则: 仅删除自己的笔记本记录、文件副本与学习内容
- 克隆规则: 复制笔记本信息并物理复制文件

## 数据与状态
- Notebook(核心): id, title, description, owner, isPublic, createdAt, updatedAt
- 文件: filePath, originalFilename, fileSize, fileExists, analyzed
- 标签/封面: tags, categories, coverImageUrl
- 统计/评分: viewCount, likeCount, favoriteCount, cloneCount, averageRating, ratingCount
- 分析产出: difficultyLevel, completionRate, chapterCount, sentenceCount, quizCount
- 热度: hotScore, hotScoreUpdatedAt
- 克隆: clonedFrom

## 接口参考（研发）
- `GET /api/notebooks`
- `POST /api/notebooks`
- `GET /api/notebooks/{id}`
- `PUT /api/notebooks/{id}`
- `DELETE /api/notebooks/{id}`
- `POST /api/notebooks/{id}/upload`
- `POST /api/notebooks/{id}/clone`

## 页面与入口
- `NotebookListPage`
- `NotebookDetailPage`
- `CreateNotebookModal`

## 权限与角色
- 仅登录用户可管理自己的笔记本
- 仅笔记本所有者可编辑/删除/上传/公开

## 用户场景
- 创建笔记本并上传学习材料
- 编辑标题/描述/标签/封面
- 删除笔记本并清理文件副本

## 验收标准
- 每用户笔记本数量不超过上限
- 上传格式/大小校验生效
- 删除只影响自身记录与文件

## 依赖与关联模块
- `docs/contexts/analysis/analysis.md`
- `docs/contexts/notebook/public-notebooks.md`
- `docs/contexts/notebook/social.md`
