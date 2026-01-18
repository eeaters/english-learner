import { Button, Card, Form, Input, Typography, message } from 'antd'
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { login } from '../api/auth'
import { getApiErrorMessage } from '../api/client'
import { useAuthStore } from '../store/auth'

const { Title, Paragraph, Text } = Typography

export default function Login() {
  const [submitting, setSubmitting] = useState(false)
  const [messageApi, contextHolder] = message.useMessage()
  const navigate = useNavigate()
  const setTokens = useAuthStore((state) => state.setTokens)

  const handleFinish = async (values: { username: string; password: string }) => {
    try {
      setSubmitting(true)
      const tokens = await login(values)
      setTokens(tokens.accessToken, tokens.refreshToken)
      messageApi.success('登录成功')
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
        <Title level={2}>欢迎回来</Title>
        <Paragraph>登录后继续你的笔记本练习。</Paragraph>
        <Form layout="vertical" onFinish={handleFinish}>
          <Form.Item label="用户名" name="username" required>
            <Input placeholder="demo_user" />
          </Form.Item>
          <Form.Item label="密码" name="password" required>
            <Input.Password placeholder="请输入密码" />
          </Form.Item>
          <Button type="primary" htmlType="submit" block size="large" loading={submitting}>
            登录
          </Button>
        </Form>
        <Text className="auth__note">
          登录会调用 `/api/auth/login`。
        </Text>
        <div className="auth__footer">
          <Text>还没有邀请码？</Text>
          <Link to="/register">去注册</Link>
        </div>
      </Card>
    </div>
  )
}
