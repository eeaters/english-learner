# 模块关系图

```
Identity ----(认证/授权)----> Notebook ----(内容来源)----> Analysis ----(学习内容)----> Learning
    |                                  |                               |
    |                                  +----(公开可见)----> Support <---+
    +----(用户/角色)------------------------------(治理/反馈)------------+
```

## 关系说明
- Identity -> Notebook: 身份与资源归属，访问控制依赖身份与角色
- Notebook -> Analysis: 笔记本文件触发分析与内容产出
- Analysis -> Learning: 学习内容来自分析结果
- Notebook -> Support: 公开内容治理与用户反馈可指向笔记本
- Identity -> Support: 管理员权限与用户身份用于治理与反馈处理
