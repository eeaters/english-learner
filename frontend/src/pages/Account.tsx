import { Button, Card, Descriptions, Spin, Typography, message } from 'antd'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getCurrentUser, refreshTokens } from '../api/auth'
import { getApiErrorMessage, isUnauthorized } from '../api/client'
import type { UserProfile } from '../api/types'
import { useAuthStore } from '../store/auth'

const { Title, Paragraph, Text } = Typography

const formatDateTime = (value?: string | null) => {
  if (!value) {
    return '未知'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return '未知'
  }
  return date.toLocaleString()
}

export default function Account() {
  const [profile, setProfile] = useState<UserProfile | null>(null)
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [messageApi, contextHolder] = message.useMessage()
  const navigate = useNavigate()
  const refreshToken = useAuthStore((state) => state.refreshToken)
  const clearTokens = useAuthStore((state) => state.clearTokens)
  const setTokens = useAuthStore((state) => state.setTokens)

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true)
        const user = await getCurrentUser()
        setProfile(user)
      } catch (error) {
        if (isUnauthorized(error)) {
          clearTokens()
          navigate('/login')
          return
        }
        messageApi.error(getApiErrorMessage(error))
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [clearTokens, messageApi, navigate])

  const handleRefreshToken = async () => {
    if (!refreshToken) {
        messageApi.error('缺少刷新令牌，请重新登录。')
      clearTokens()
      navigate('/login')
      return
    }
    try {
      setRefreshing(true)
      const tokens = await refreshTokens(refreshToken)
      setTokens(tokens.accessToken, tokens.refreshToken)
      messageApi.success('令牌已刷新')
    } catch (error) {
      messageApi.error(getApiErrorMessage(error))
    } finally {
      setRefreshing(false)
    }
  }

  const handleLogout = () => {
    clearTokens()
    messageApi.success('已退出登录')
    navigate('/login')
  }

  return (
    <div className="account">
      {contextHolder}
      <Card className="account__card" bordered={false}>
        <Title level={2}>个人中心</Title>
        <Paragraph>查看账户信息并管理登录状态。</Paragraph>
        {loading ? (
          <Spin />
        ) : profile ? (
          <Descriptions column={1} size="small" className="account__details">
            <Descriptions.Item label="用户名">{profile.username}</Descriptions.Item>
            <Descriptions.Item label="邮箱">{profile.email}</Descriptions.Item>
            <Descriptions.Item label="角色">{profile.role}</Descriptions.Item>
            <Descriptions.Item label="注册时间">
              {formatDateTime(profile.createdAt)}
            </Descriptions.Item>
            <Descriptions.Item label="上次登录">
              {formatDateTime(profile.lastLoginAt)}
            </Descriptions.Item>
          </Descriptions>
        ) : (
          <Text type="secondary">暂无个人信息。</Text>
        )}
        <div className="account__actions">
          <Button onClick={() => navigate('/notebooks')}>我的笔记本</Button>
          <Button onClick={handleRefreshToken} loading={refreshing}>
            刷新令牌
          </Button>
          <Button type="primary" danger onClick={handleLogout}>
            退出登录
          </Button>
        </div>
      </Card>
    </div>
  )
}
