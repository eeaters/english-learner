# 模块: 用户 (User)

## 目标与范围
- 覆盖用户注册、登录、密码重置、Token刷新、用户信息查看/修改
- 注册依赖邀请码校验（详见 `docs/contexts/identity/invitation.md`）

## 用户流程
- 注册: 邀请码校验 -> 创建用户 -> 返回Access/Refresh Token
- 登录: 用户名+密码 -> 返回Access/Refresh Token
- 密码重置: 邮箱 -> 生成随机密码 -> 发送邮件 -> 用户登录后自行修改
- Token刷新: 使用Refresh Token换取新的Access/Refresh Token

## 业务规则
- 用户名唯一，3-20字符（字母/数字/下划线）
- 密码6-20字符，BCrypt加密存储
- Access Token有效期: 开发环境1天/生产环境7天（可配置）
- Refresh Token有效期30天，且只能使用一次

## 数据与状态
- User: id, username, password, email, role, invitationCode, createdAt, lastLoginAt

## 接口参考（研发）
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `POST /api/auth/forgot-password`
- `POST /api/auth/refresh`

## 页面与入口
- `LoginPage`
- `RegisterPage`
- `ProfilePage`

## 权限与角色
- 注册/登录/密码重置/刷新为公开接口
- 获取/修改用户信息需登录

## 用户场景
- 新用户使用邀请码注册并完成登录
- 老用户登录后查看个人信息
- 忘记密码后通过邮箱获取临时密码

## 验收标准
- 无效邀请码无法注册
- 登录成功返回Access/Refresh Token
- 密码重置后能用新密码登录
- Refresh Token仅可使用一次

## 依赖与关联模块
- `docs/contexts/identity/invitation.md`
- `docs/contexts/identity/permissions.md`
