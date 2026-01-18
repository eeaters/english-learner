# 模块: 邀请码 (Invitation)

## 目标与范围
- 覆盖邀请码生成、验证与管理
- 作为注册前置条件，不负责用户认证流程

## 用户流程
- 生成邀请码: 设置最大次数与有效期 -> 返回邀请码(可选二维码)
- 注册验证: 校验邀请码存在、次数与有效期
- 邀请码管理: 列表查看、复制、删除

## 业务规则
- 邀请码为8位大写字母+数字组合
- maxUses默认10次，可自定义
- usedCount初始为0，注册成功后+1
- expiresAt = createdAt + 有效期天数
- 校验条件: code存在 && usedCount < maxUses && 未过期

## 数据与状态
- InvitationCode: id, code, maxUses, usedCount, expiresAt, createdBy, createdAt

## 接口参考（研发）
- `POST /api/invitations/validate`
- `POST /api/invitations`
- `GET /api/invitations`
- `DELETE /api/invitations/{id}`

## 页面与入口
- `InvitationCodePage`

## 权限与角色
- 生成/管理需要登录
- 验证接口可在注册页调用

## 用户场景
- 管理员/用户生成邀请码并分享
- 注册页面实时校验邀请码
- 查看/删除自己生成的邀请码

## 验收标准
- 邀请码唯一且可设置次数/有效期
- 超次数或过期的码无法通过校验
- 删除后不可再使用

## 依赖与关联模块
- `docs/contexts/identity/user.md`
