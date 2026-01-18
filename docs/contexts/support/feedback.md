# 模块: 用户反馈 (Feedback)

## 目标与范围
- 覆盖用户反馈提交、列表、详情与管理员回复

## 用户流程
- 用户提交反馈 -> 系统记录 -> 管理员处理/回复 -> 用户查看状态

## 业务规则
- 类型: Bug报告/功能建议/内容问题/AI分析问题/其他
- 必填: 标题、类型、内容
- 可选: 关联笔记本ID
- 状态: 待处理/处理中/已解决/已关闭
- 防刷: 同一用户1分钟内最多提交3条

## 数据与状态
- Feedback: id, userId, title, type, content, status, notebookId, reply, createdAt

## 接口参考（研发）
- `POST /api/feedback`
- `GET /api/feedback`
- `GET /api/feedback/{id}`

## 页面与入口
- `FeedbackButton`
- 反馈列表/详情页（待设计）

## 权限与角色
- 提交与查看需要登录
- 管理员可查看/回复所有反馈

## 用户场景
- 提交反馈并跟踪处理状态
- 管理员回复并关闭反馈

## 验收标准
- 标题/类型/内容必填
- 频率限制生效（1分钟3条）
- 状态流转清晰可见

## 依赖与关联模块
- `docs/contexts/identity/permissions.md`
