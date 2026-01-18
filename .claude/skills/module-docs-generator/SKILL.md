---
name: module-docs-generator
description: Generate standardized module documentation structure with 4 files (README.md, requirements.md, database-design.md, api-design.md) for software projects. Use when creating module documentation for new features or modules, documenting business modules following established template structures, or generating documentation with specific formatting requirements. The skill provides templates and a Python generator script to ensure consistency across all module documentation.
---

# Module Docs Generator

## Overview

Generate standardized module documentation for software projects, producing 4 structured markdown files that follow consistent formatting and content requirements.

## Quick Start

Use this workflow when user asks to create module documentation:

```
1. 收集模块信息 → 2. 生成文档 → 3. 完善内容 → 4. 质量检查
```

## Workflow

### Step 1: 收集模块信息

通过交互式问答收集模块的以下信息：

**必需信息：**
- 模块中文名称（如：订单模块）
- 模块英文名称（如：order）
- 模块概述（1-3句话描述）
- 功能列表（每个功能的名称和描述）

**文档特定信息：**

**requirements.md 需要：**
- 数据模型（字段定义、类型、约束）
- 每个功能的业务流程和业务规则
- 异常处理场景
- 安全要求（如适用）

**database-design.md 需要：**
- 完整的 CREATE TABLE DDL 语句
- 测试数据的 INSERT 语句（DML）
- 可选：表的简单描述（不超过150字）
- **⚠️ 重要：所有字段必须包含 COMMENT 注释**
- **⚠️ 限制：该文件只包含 DDL/DML 和可选的表描述，不得包含其他内容**

**api-design.md 需要：**
- 接口列表（名称、方法、路径、描述）
- 每个接口的请求参数和响应格式
- 参数验证规则
- TypeScript 数据模型定义

### Step 2: 生成文档

收集信息后，使用以下两种方式之一生成文档：

**方式 1: 使用模板直接生成（推荐）**

基于 [format-guidelines.md](references/format-guidelines.md) 中的格式规范，直接创建4个文档文件。这种方式更灵活，可以根据实际情况调整内容。

**方式 2: 使用生成脚本（可选）**

如果用户提供了完整的结构化数据，可以使用 Python 脚本：

```python
# 导入生成器
import sys
sys.path.insert(0, '/private/tmp/module-docs-generator/scripts')
from generate_docs import ModuleDocGenerator

# 准备数据
data = {
    'module_name': '订单模块',
    'module_description': '订单模块负责订单创建、支付、发货等流程管理',
    'functions': [
        {'name': '创建订单', 'description': '用户创建新订单'},
        {'name': '查询订单', 'description': '查询订单详情'}
    ],
    'technologies': ['Spring Boot', 'MySQL', 'Redis'],
    'data_model': [
        {'name': 'order_no', 'type': 'String', 'required': '是', 'constraints': '唯一，32位字符'}
    ],
    'tables': [
        {
            'name': 'orders',
            'description': '订单表，存储订单基本信息，包括订单号、用户ID、订单金额等。订单状态包括待支付、已支付、已发货、已完成。',
            'ddl': '''CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  `status` VARCHAR(20) NOT NULL COMMENT '订单状态',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';''',
            'dml': '''INSERT INTO `orders` (`order_no`, `user_id`, `total_amount`, `status`) VALUES
('ORD20250112001', 1, 299.99, 'PENDING'),
('ORD20250112002', 2, 599.99, 'PAID');'''
        }
    ],
    'apis': [
        {
            'name': '创建订单',
            'method': 'POST',
            'path': '/api/orders',
            'auth_required': True,
            'description': '创建新订单'
        }
    ]
}

# 生成文档
generator = ModuleDocGenerator(skill_path='/private/tmp/module-docs-generator')
generator.generate_all(data, './docs/modules/order')
```

⚠️ **注意**: 脚本生成的是基础模板，仍需要手动补充和完善内容。

### Step 3: 完善内容

生成基础文档后，需要补充和完善以下内容：

1. **README.md**
   - 确保功能列表完整
   - 添加技术要点
   - 检查文档索引链接

2. **requirements.md**
   - 补充详细的业务流程图
   - 添加完整的业务规则说明
   - 完善异常处理表格
   - 添加安全要求和第三方服务说明

3. **database-design.md**
   - **⚠️ 确保文件只包含 DDL/DML 和可选的表描述，不得包含其他内容**
   - 添加表的简单描述（不超过150字）
   - 确保DDL语句可直接执行
   - **⚠️ 检查所有字段都有 COMMENT 注释**（强制要求）
   - 添加测试数据的 INSERT 语句（DML）
   - 验证索引定义

4. **api-design.md**
   - 添加详细的参数验证规则
   - 补充完整的响应示例
   - 添加 TypeScript 类型定义
   - 提供 curl 调用示例

### Step 4: 质量检查

生成完成后，对照 [format-guidelines.md](references/format-guidelines.md) 中的质量检查清单进行验证：

- [ ] 所有4个文档文件都已创建
- [ ] README.md 包含完整的文档索引
- [ ] requirements.md 包含完整的功能需求和业务流程
- [ ] database-design.md 的DDL语句可直接执行
- [ ] database-design.md 所有字段都有 COMMENT 注释
- [ ] database-design.md 包含表的简单描述（不超过150字）
- [ ] database-design.md 包含测试数据的 INSERT 语句（DML）
- [ ] **database-design.md 只包含 DDL/DML 和可选的表描述，没有其他内容**
- [ ] api-design.md 包含所有接口的详细定义
- [ ] 所有链接使用相对路径
- [ ] 所有表格格式正确
- [ ] 所有代码块指定了语言
- [ ] 包含文档版本和最后更新日期

## Resources

### Templates

位于 `assets/templates/`，提供4个基础模板文件：

- `README.template.md` - 模块索引页模板
- `requirements.template.md` - 需求文档模板
- `database-design.template.md` - 数据库设计模板
- `api-design.template.md` - API设计模板

### References

- **[format-guidelines.md](references/format-guidelines.md)** - 完整的格式规范文档，包含：
  - 4个文档的详细格式要求
  - Markdown 编写规范
  - 命名规范
  - 质量检查清单

生成文档时，应该先阅读此文件以确保格式正确。

### Scripts

- `generate_docs.py` - Python 文档生成脚本

⚠️ **重要**: 此脚本主要用于生成基础模板，不能完全替代人工完善。实际使用时，应该：
1. 使用脚本生成基础框架
2. 根据实际情况补充和完善内容
3. 进行质量检查

## Best Practices

1. **先收集信息，再生成文档**
   - 不要一次性生成所有内容
   - 通过交互式问答逐步收集信息
   - 优先使用方式1（基于模板直接生成）

2. **保持格式一致性**
   - 严格遵循 format-guidelines.md 中的格式要求
   - 使用统一的命名规范
   - 保持文档结构一致

3. **注重内容质量**
   - 业务流程图要清晰易懂
   - 参数验证规则要具体（提供正则表达式）
   - **⚠️ 数据库设计文档严格限制**：
     - 只包含 DDL（CREATE TABLE）和 DML（INSERT）
     - 可选添加表的简单描述（不超过150字）
     - **不得包含字段说明表格、业务规则等其他内容**
     - 所有字段必须包含 COMMENT 注释
   - API 示例要完整可运行

4. **参考现有文档**
   - 项目中已存在的 docs/modules/user/ 是很好的参考
   - 对比参考文档检查格式是否一致

## Common Scenarios

**场景 1: 创建全新的模块文档**

```
用户: 帮我创建一个订单模块的文档

你的步骤:
1. 收集订单模块的基本信息（功能、数据模型、API）
2. 基于模板生成4个文档
3. 补充详细的业务流程和接口定义
4. 质量检查
```

**场景 2: 只生成特定文档**

```
用户: 我只需要 API 设计文档

你的步骤:
1. 收集接口信息
2. 只生成 api-design.md
3. 参考 format-guidelines.md 确保格式正确
```

**场景 3: 更新现有模块文档**

```
用户: 更新用户模块的文档，添加新功能

你的步骤:
1. 读取现有文档
2. 在相应章节添加新功能
3. 更新功能列表和索引
4. 确保格式一致性
```

## Important Notes

- 输出目录应为 `docs/modules/[module-name]/`
- 使用相对路径链接其他文档
- 日期格式统一使用 `YYYY-MM-DD`
- 所有代码块必须指定语言（sql、json、bash、typescript）
- 生成的文档应使用中文编写
