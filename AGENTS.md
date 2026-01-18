# 项目约定

## 技术简介
### 后端
- 语言/运行时: Java 21 (JDK 21)
- 框架: Spring Boot 3.x
- 构建: Maven
- 数据存储: 开发期内存实现，生产使用 MongoDB
- 安全: Spring Security + JWT
- 对象转换: 字段相同较多时优先使用 MapStruct

### 前端
- 框架: React 18 + TypeScript
- 构建: Vite
- UI: Ant Design
- 状态管理: Zustand
- 路由: React Router v6
- 动画: Framer Motion
- 请求: Axios

## Java 技术要求
- 使用 JDK 21
- 优先使用新特性（如 `record`、模式匹配等）
- 当对象字段相同且数量较多时，优先使用 MapStruct 进行 DTO/Entity 转换

## Claude CLI 自动化
- 使用 zt-exec 执行本地 Claude CLI
- 命令默认加 `--dangerously-skip-permissions`
- 通过 `ANTHROPIC_API_KEY` 注入鉴权（无需 `claude auth login`）

## 运行端口
- 前端: 4000
- 后端: 8000
