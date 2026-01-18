# EnglishNoteBookLLM 文档

## 目的
- 面向产品/项目阅读，按业务模块组织
- 每个模块有独立入口与说明

## 快速开始
1. 先读模块索引: `docs/contexts/README.md`
2. 进入具体模块查阅功能说明
3. 技术细节查看相关专题（如算法/队列）
4. 模块关系图: `docs/contexts/context-map.md`

## 最终文档结构
```
docs/
├── README.md
└── contexts/
    ├── README.md
    ├── context-map.md
    ├── TEMPLATE.md
    ├── identity/
    │   ├── README.md
    │   ├── user.md
    │   ├── invitation.md
    │   └── permissions.md
    ├── notebook/
    │   ├── README.md
    │   ├── notebook.md
    │   ├── public-notebooks.md
    │   ├── social.md
    │   ├── hot-score.md
    │   ├── recommendation.md
    │   ├── moderation.md
    │   └── feedback.md
    ├── analysis/
    │   ├── README.md
    │   ├── analysis.md
    │   ├── ai-analysis.md
    │   ├── claude-code.md
    │   └── task-queue.md
    ├── learning/
    │   ├── README.md
    │   └── learning.md
    └── support/
        ├── README.md
        ├── feedback.md
        └── moderation.md
```

## 文档规范
- 新模块文档基于 `docs/contexts/TEMPLATE.md`
- 模块文档包含: 目标与范围/用户流程/规则/数据与状态/入口/权限/关联模块
- 避免重复内容，跨模块请用关联引用

## 更新流程
1. 更新相关模块文档
2. 更新所属上下文 `README.md`
3. 如有新增上下文/模块，同步更新 `docs/contexts/README.md`
