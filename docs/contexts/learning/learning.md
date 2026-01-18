# 模块: 学习功能 (Learning)

## 目标与范围
- 覆盖中译英、听力填空与学习进度统计
- 依赖AI分析输出的句子与题库

## 用户流程
- 选择学习模式 -> 生成题目 -> 用户提交答案 -> 校验 -> 记录进度
- 结束学习 -> 展示总结与得分

## 业务规则
- 中译英评分: 大小写敏感、标点忽略、空格严格
- 每次练习10-20句，最多允许5次错误
- 听力填空: 音频播放、挖空规则见AI分析主题
- 进度统计: 已完成句子、得分、学习时长、最后学习时间

## 数据与状态
- LearningContent: 句子、难度、词汇、章节、排序
- LearningProgress: 完成情况、得分、学习时间统计

## 接口参考（研发）
- `GET /api/learning/{notebookId}/start`
- `POST /api/learning/{sessionId}/check`
- `GET /api/learning/{notebookId}/progress`
- `POST /api/learning/{sessionId}/complete`

## 页面与入口
- `LearningHomePage`
- `ChineseToEnglishPage`
- `ListeningPage`
- `LearningProgressPage`

## 权限与角色
- 仅登录用户可学习与查看进度

## 用户场景
- 选择学习模式开始练习
- 提交答案并获得即时反馈
- 查看学习进度与总结

## 验收标准
- 单次练习10-20题
- 最多错误次数限制生效
- 评分规则与提示一致

## 依赖与关联模块
- `docs/contexts/analysis/analysis.md`
- `docs/contexts/notebook/notebook.md`
