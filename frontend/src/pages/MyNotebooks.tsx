import { Button, Card, List, Tag, Typography, message } from 'antd'
import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getCurrentUser, refreshTokens } from '../api/auth'
import { getApiErrorMessage, isUnauthorized } from '../api/client'
import { listMyNotebooks } from '../api/notebooks'
import type { NotebookSummary, UserProfile } from '../api/types'
import { useAuthStore } from '../store/auth'

const { Title, Paragraph, Text } = Typography

const formatDate = (value?: string | null) => {
  if (!value) {
    return '未知'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return '未知'
  }
  return date.toLocaleDateString()
}

export default function MyNotebooks() {
  const [profile, setProfile] = useState<UserProfile | null>(null)
  const [notebooks, setNotebooks] = useState<NotebookSummary[]>([])
  const [loadingProfile, setLoadingProfile] = useState(true)
  const [loadingNotebooks, setLoadingNotebooks] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [messageApi, contextHolder] = message.useMessage()
  const navigate = useNavigate()
  const refreshToken = useAuthStore((state) => state.refreshToken)
  const clearTokens = useAuthStore((state) => state.clearTokens)
  const setTokens = useAuthStore((state) => state.setTokens)

  const greeting = useMemo(() => {
    if (!profile) {
      return '我的笔记本'
    }
    return `你好，${profile.username}`
  }, [profile])

  useEffect(() => {
    const load = async () => {
      try {
        setLoadingProfile(true)
        const user = await getCurrentUser()
        setProfile(user)
      } catch (err) {
        if (isUnauthorized(err)) {
          clearTokens()
          navigate('/login')
          return
        }
        setError(getApiErrorMessage(err))
      } finally {
        setLoadingProfile(false)
      }

      try {
        setLoadingNotebooks(true)
        const response = await listMyNotebooks({ page: 1, size: 12 })
        setNotebooks(response.items)
      } catch (err) {
        if (isUnauthorized(err)) {
          clearTokens()
          navigate('/login')
          return
        }
        setError(getApiErrorMessage(err))
      } finally {
        setLoadingNotebooks(false)
      }
    }

    load()
  }, [clearTokens, navigate])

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
    } catch (err) {
      messageApi.error(getApiErrorMessage(err))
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
    <div className="dashboard">
      {contextHolder}
      <div className="dashboard__header">
        <div>
          <Title level={2}>{greeting}</Title>
          <Paragraph>管理你的笔记本与学习进度。</Paragraph>
          {profile ? (
            <Text className="dashboard__meta">
              {profile.email} - 注册于 {formatDate(profile.createdAt)}
            </Text>
          ) : null}
        </div>
        <div className="dashboard__actions">
          <Button onClick={handleRefreshToken} loading={refreshing}>
            刷新令牌
          </Button>
          <Button type="primary" danger onClick={handleLogout}>
            退出登录
          </Button>
        </div>
      </div>

      {error ? <Paragraph className="dashboard__error">{error}</Paragraph> : null}

      <Card className="dashboard__panel" bordered={false}>
        <List
          loading={loadingProfile || loadingNotebooks}
          dataSource={notebooks}
          grid={{ gutter: 16, xs: 1, sm: 2, md: 3 }}
          locale={{ emptyText: '暂无笔记本，登录后创建一个吧。' }}
          renderItem={(item) => (
            <List.Item>
              <Card className="dashboard__card" title={item.title}>
                <Paragraph className="dashboard__desc">
                  {item.description || '暂无简介。'}
                </Paragraph>
                <div className="dashboard__tags">
                  {item.isPublic ? (
                    <Tag color={item.publicApproved ? 'green' : 'orange'}>
                      {item.publicApproved ? '公开' : '待审核'}
                    </Tag>
                  ) : (
                    <Tag color="default">私密</Tag>
                  )}
                  <Tag color={item.analyzed ? 'orange' : 'blue'}>
                    {item.analyzed ? '已分析' : '待分析'}
                  </Tag>
                  <Tag>{item.fileExists ? '已上传文件' : '未上传文件'}</Tag>
                </div>
                <div className="dashboard__meta-row">
                  <span>{item.originalFilename || '暂无文件'}</span>
                  <span>更新于 {formatDate(item.updatedAt)}</span>
                </div>
                <div className="dashboard__actions-row">
                  <Button size="small" onClick={() => navigate(`/notebooks/${item.id}`)}>
                    查看内容
                  </Button>
                </div>
              </Card>
            </List.Item>
          )}
        />
      </Card>
    </div>
  )
}
