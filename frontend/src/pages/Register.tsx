import { Button, Card, Form, Input, Typography, message } from 'antd'
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register } from '../api/auth'
import { getApiErrorMessage } from '../api/client'
import { useAuthStore } from '../store/auth'

const { Title, Paragraph, Text } = Typography

export default function Register() {
  const [submitting, setSubmitting] = useState(false)
  const [messageApi, contextHolder] = message.useMessage()
  const navigate = useNavigate()
  const setTokens = useAuthStore((state) => state.setTokens)

  const handleFinish = async (values: {
    invitationCode: string
    username: string
    email: string
    password: string
    confirmPassword: string
  }) => {
    try {
      setSubmitting(true)
      const tokens = await register(values)
      setTokens(tokens.accessToken, tokens.refreshToken)
      messageApi.success('账号创建成功')
      navigate('/notebooks')
    } catch (error) {
      messageApi.error(getApiErrorMessage(error))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="auth">
      {contextHolder}
      <Card className="auth__card" bordered={false}>
        <Title level={2}>申请邀请码</Title>
        <Paragraph>输入邀请码创建账号。</Paragraph>
        <Form layout="vertical" onFinish={handleFinish}>
          <Form.Item label="邀请码" name="invitationCode" required>
            <Input placeholder="DEMO2024" />
          </Form.Item>
          <Form.Item label="用户名" name="username" required>
            <Input placeholder="demo_user" />
          </Form.Item>
          <Form.Item label="邮箱" name="email" required>
            <Input placeholder="demo@example.com" />
          </Form.Item>
          <Form.Item label="密码" name="password" required>
            <Input.Password placeholder="设置密码" />
          </Form.Item>
          <Form.Item label="确认密码" name="confirmPassword" required>
            <Input.Password placeholder="再次输入密码" />
          </Form.Item>
          <Button type="primary" htmlType="submit" block size="large" loading={submitting}>
            创建账号
          </Button>
        </Form>
        <Text className="auth__note">
          注册会调用 `/api/auth/register`。
        </Text>
        <div className="auth__footer">
          <Text>已有账号？</Text>
          <Link to="/login">去登录</Link>
        </div>
      </Card>
    </div>
  )
}
