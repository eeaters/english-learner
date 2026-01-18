# Project Skills

此目录包含项目特定的 Claude Code skills。

## 可用的 Skills

### module-docs-generator

模块文档生成器，用于生成标准化的模块文档结构。

**功能：**
- 生成 4 个标准文档：README.md, requirements.md, database-design.md, api-design.md
- 提供统一的文档格式模板
- 确保所有模块文档保持一致的结构和质量

**使用方式：**

直接在对话中告诉 Claude 你需要创建模块文档，例如：

```
帮我创建一个订单模块的文档
生成支付模块的需求文档和 API 设计
为商品管理模块创建完整的模块文档
```

Claude 会自动触发这个 skill，并引导你完成文档创建流程。

**文档格式：**

参考 `docs/modules/user/` 目录下的文档示例，查看完整的文档格式和内容要求。

**技能内容：**

- `SKILL.md` - Skill 的主要说明文件
- `assets/templates/` - 4 个文档模板
- `references/format-guidelines.md` - 详细的格式规范
- `scripts/generate_docs.py` - Python 生成脚本（可选）

## 目录结构

```
.claude/skills/
├── README.md                    # 本文件
├── module-docs-generator.skill  # 打包的 skill 文件
└── module-docs-generator/       # 解压的 skill 目录
    ├── SKILL.md
    ├── assets/
    ├── references/
    └── scripts/
```

## 添加新 Skills

如果要添加新的项目特定 skill：

1. 创建 skill 目录
2. 添加 SKILL.md 文件（必需）
3. 添加相关资源文件（可选）
4. 使用 package_skill.py 打包成 .skill 文件

## 注意

- 项目级别的 skills 会在当前项目中被自动识别和使用
- 这些 skills 不会影响其他项目
