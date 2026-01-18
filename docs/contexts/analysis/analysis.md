# 模块: AI内容分析 (Analysis)

## 目标与范围
- 覆盖文件解析、AI分析、章节/题库生成与进度跟踪
- 技术实现细节见 `docs/contexts/analysis/ai-analysis.md`

## 用户流程
- 上传文件 -> 提交分析任务 -> 异步分析 -> 产出章节/句子/题库 -> 持久化
- 前端轮询任务进度，完成后展示结果

## 业务规则
- 支持格式: PDF/Word
- 解析工具: PDFBox/POI
- 输出包含章节、英文句子、中文翻译、难度、重点词汇、挖空版本
- 挖空规则: 名词优先，其次动词/形容词，1-3个词，不挖空专有名词/数字
- 进度状态: 等待中/进行中/已完成/失败

## 数据与状态
- AnalysisTask: 任务状态、进度、开始/结束时间
- AnalysisResult: summary, keyTopics, difficultyLevel
- Chapter: 标题、摘要、顺序、题目/句子统计
- StudySentence: sentenceEn, sentenceCn, difficulty, vocabulary
- QuizQuestion: clozeQuestion, answer
- LearningContent: notebookId, chapter, sentenceEn, sentenceCn, difficulty, vocabulary, order

## 接口参考（研发）
- `POST /api/analysis/submit`
- `GET /api/analysis/{taskId}/progress`
- `GET /api/analysis/{taskId}/result`
- `GET /api/notebooks/{notebookId}/chapters`
- `GET /api/chapters/{chapterId}`

## 页面与入口
- `AnalysisPage`

## 权限与角色
- 仅登录用户可提交任务与查看结果
- 仅笔记本所有者可访问分析结果

## 用户场景
- 上传文件后查看分析进度
- 分析完成后查看章节/句子/题库

## 验收标准
- 仅支持PDF/Word解析
- 进度状态可见且可刷新
- 仅所有者可查看结果

## 依赖与关联模块
- `docs/contexts/notebook/notebook.md`
- `docs/contexts/learning/learning.md`
- `docs/contexts/analysis/ai-analysis.md`
- `docs/contexts/analysis/claude-code.md`
- `docs/contexts/analysis/task-queue.md`
