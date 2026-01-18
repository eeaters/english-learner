# 模块文档格式规范

本文档定义了模块文档的格式规范，确保所有模块文档保持一致的结构和质量。

## 文档结构

每个模块应包含以下4个文档文件：

```
docs/modules/[module-name]/
├── README.md              # 模块概述和导航
├── requirements.md        # 产品需求文档
├── database-design.md     # 数据库设计
└── api-design.md          # API接口文档
```

## 1. README.md（模块索引页）

### 目的
提供模块的快速概览，作为模块文档的入口和导航。

### 格式要���

```markdown
# [模块名称]

## 模块概述
- 简要描述模块职责（1-3句话）
- 说明模块在整个系统中的作用

## 功能列表
- 功能1 - 简短描述
- 功能2 - 简短描述
- ...

## 技术要点
- 关键技术1
- 关键技术2
- ...

## 文档索引

### 核心文档
- **[需求文档 (requirements.md)](./requirements.md)** - 产品需求文档
  - 数据模型（实体属性、状态定义）
  - 功能需求（核心功能列表，每个功能包含业务流程和业务规则）
  - 异常处理（分类说明）
  - 安全要求（如适用）
  - 第三方服务（如适用）

- **[API设计 (api-design.md)](./api-design.md)** - API接口文档
  - 接口概览（表格形式）
  - 通用说明（响应格式、状态码、认证方式）
  - 接口详情（每个接口包含：接口信息、请求参数、参数验证规则、响应示例）
  - 数据模型（TypeScript定义）
  - 错误码说明
  - 调用示例（curl命令）

- **[数据库设计 (database-design.md)](./database-design.md)** - 数据库DDL和DML语句
  - DDL：表结构定义（CREATE TABLE）
  - DML：测试数据（INSERT 语句）
  - 字段注释和索引定义

## 快速链接
- [返回项目文档首页](../README.md)

---
最后更新：YYYY-MM-DD
```

### 关键点
- 使用链接跳转到其他文档
- 在文档索引中简要说明各文档内容
- 包含最后更新日期

## 2. requirements.md（需求文档）

### 目的
详细描述模块的业务需求、数据模型和功能规范。

### 格式要求

```markdown
# [模块名称]需求文档

## 1. 功能概述

简要描述模块提供的核心功能（2-3句话）。

## 2. 数据模型

### 2.1 实体属性

使用表格形式：

| 字段     | 类型     | 必填 | 约束规则                    |
|---------|--------|----|--------------------------|
| field1  | String | 是  | 唯一，1-64个字符              |
| field2  | String | 否  | 需符合邮箱格式                  |
| field3  | String | 否  | 加密存储，可为空，6-20位字符         |

## 3. 功能需求

### 3.1 [功能名称]

#### 业务流程

使用流程图（基于文本的流程）：

```
用户操作
    ↓
后端处理
    ├─ 分支1 → 结果1
    └─ 分支2 → 结果2
```

#### 业务规则

使用编号列表：
1. 规则1
2. 规则2
3. ...

### 3.2 [下一个功能]
...

## 4. [第三方服务说明]（可选）

如短信服务、支付服务、邮件服务等。

### 4.1 服务商

**服务商名称**

### 4.2 配置说明

## 5. 安全要求（可选）

### 5.1 数据安全

### 5.2 接口安全

### 5.3 Token管理（如适用）

## 6. 异常处理

### 6.1 异常分类

使用表格：

| 异常场景    | 提示信息            | 处理方式   |
|----------|-----------------|--------|
| 场景1      | "提示文本"          | 处理说明   |
| 场景2      | "提示文本"          | 处理说明   |

---
```

### 关键点
- 数据模型使用表格，清晰展示字段约束
- 业务流程使用文本流程图，易于理解
- 业务规则使用编号列表，便于引用
- 异常处理分类展示，包含场景、提示信息、处理方式

## 3. database-design.md（数据库设计）

### 目的
提供可直接执行的数据库DDL和DML语句。

### 格式要求

```markdown
# [模块名称]数据库设计

## [表名]

**表说明**：（不超过150字的简单描述）

### DDL（建表语句）

```sql
CREATE TABLE `table_name` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `field1` VARCHAR(64) NOT NULL COMMENT '字段说明',
  `field2` VARCHAR(255) DEFAULT NULL COMMENT '字段说明',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_field1` (`field1`),
  KEY `idx_field2` (`field2`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='表说明';
```

### DML（测试数据）

```sql
INSERT INTO `table_name` (`field1`, `field2`) VALUES ('test1', 'test2');
```

---
```

### 关键点
- **⚠️ 文档内容限制：只包含 DDL/DML 和可选的表描述，不得包含其他内容**
- **⚠️ 强制要求：所有字段必须包含 COMMENT 注释**
- 提供完整可执行的DDL语句
- 提供测试数据的 INSERT 语句（DML）
- 可选添加表的简单描述（不超过150字）
- 定义主键、唯一键、索引
- 使用utf8mb4字符集
- 包含created_at和updated_at时间戳字段

## 4. api-design.md（API设计）

### 目的
提供完整的API接口文档，包含所有接口的详细定义。

### 格式要求

```markdown
# [模块名称] API 设计文档

## 1. 接口概览

使用表格：

| 序号 | 接口名称     | HTTP方法 | 路径                        | 说明        |
|----|----------|--------|---------------------------|-----------|
| 1  | 接口名称    | POST   | /api/endpoint            | 接口描述     |
| 2  | ...       | ...    | ...                       | ...       |

---

## 2. 通用说明

### 2.1 响应格式规范

#### 成功响应（有返回数据）

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

#### 成功响应（无返回数据）

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

#### 错误响应

```json
{
  "code": 400,
  "message": "错误描述"
}
```

### 2.2 HTTP状态码

| 状态码 | 说明           |
|----|-------------|
| 200 | 成功          |
| 400 | 请求参数错误      |
| 401 | 未认证或Token过期  |
| 403 | 无权限         |
| 429 | 请求过于频繁      |
| 500 | 服务器内部错误     |

### 2.3 认证方式

说明认证方式（JWT、API Key等）

---

## 3. 接口详情

### 3.1 [接口名称]

#### 接口信息
- **路径**: `/api/endpoint`
- **方法**: `POST/GET/PUT/DELETE`
- **认证**: 需要/不需要

#### 请求参数

```json
{
  "param1": "value1",
  "param2": "value2"
}
```

| 字段    | 类型     | 必填 | 约束规则       |
|-------|--------|----|-----------|
| param1 | string | 是  | 约束说明      |
| param2 | string | 否  | 约束说明      |

#### 参数验证规则
- param1: 正则表达式或长度限制
- param2: 格式要求

#### 响应

**成功 (200)**
```json
{
  "code": 200,
  "message": "成功",
  "data": { ... }
}
```

**失败 (400)**
```json
{
  "code": 400,
  "message": "错误说明"
}
```

---

## 4. 数据模型

### 4.1 ModelName（模型说明）

```typescript
interface ModelName {
  field1: string;        // 字段说明
  field2: number;        // 字段说明
  field3?: string;       // 可选字段说明
}
```

---

## 5. 错误码说明

### 5.1 业务错误码

| 错误码  | 说明             |
|------|----------------|
| 400  | 请求参数错误         |
| 401  | 认证失败           |
| 429  | 请求过于频繁         |
| 500  | 服务器内部错误        |

### 5.2 常见错误信息

| 错误信息      | 场景   |
|-----------|----|
| 错误文本1     | 场景1 |
| 错误文本2     | 场景2 |

---

## 6. 调用示例

### 6.1 接口名称

```bash
curl -X POST http://localhost:8080/api/endpoint \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"param1":"value1"}'
```

---

**文档版本**: v1.0
**最后更新**: YYYY-MM-DD
```

### 关键点
- 统一的响应格式：`{code, message, data}`
- 完整的参数验证规则（正则表达式、长度限制）
- TypeScript类型定义
- curl调用示例
- 包含文档版本和更新日期

## 通用规范

### Markdown规范
- 使用标准Markdown语法
- 代码块指定语言（sql、json、bash、typescript等）
- 使用表格展示结构化数据
- 使用分隔线（---）分隔主要章节

### 命名规范
- 文件名使用小写字母和连字符：`database-design.md`
- 表名使用小写字母和下划线：`users`
- 字段名使用小写字母和下划线：`user_name`
- 接口路径使用小写字母和连字符：`/api/user-profile`

### 日期格式
- 使用ISO 8601格式：`YYYY-MM-DD`
- 最后更新日期统一格式：`最后更新：2025-01-07`

### 代码规范
- SQL关键字大写：`CREATE TABLE`, `PRIMARY KEY`
- JSON使用双引号
- TypeScript使用interface定义类型
- curl示例使用真实的端口号和数据

## 质量检查清单

生成文档前，确保：

- [ ] 所有4个文档文件都已创建
- [ ] README.md 包含完整的文档索引
- [ ] requirements.md 包含完整的功能需求和业务流程
- [ ] database-design.md 的DDL语句可直接执行
- [ ] database-design.md 所有字段都有 COMMENT 注释
- [ ] database-design.md 包含表的简单描述（不超过150字）
- [ ] database-design.md 包含测试数据的 INSERT 语句（DML）
- [ ] **database-design.md 只包含 DDL/DML 和可选的表描述，没有其他内容**
- [ ] api-design.md 包含所有接口的详细定义
- [ ] 所有链接都使用相对路径
- [ ] 所有表格格式正确
- [ ] 所有代码块指定了语言
- [ ] 包含文档版本和最后更新日期
