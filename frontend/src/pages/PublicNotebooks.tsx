import { Button, Card, Empty, List, Spin, Tag, Typography, message } from 'antd'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getApiErrorMessage, isUnauthorized } from '../api/client'
import { clonePublicNotebook, listPublicNotebooks } from '../api/notebooks'
import type { PublicNotebookSummary } from '../api/types'
import { useAuthStore } from '../store/auth'

const { Title, Paragraph } = Typography

export default function PublicNotebooks() {
  const [items, setItems] = useState<PublicNotebookSummary[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [cloningId, setCloningId] = useState<string | null>(null)
  const [messageApi, contextHolder] = message.useMessage()
  const navigate = useNavigate()
  const accessToken = useAuthStore((state) => state.accessToken)

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true)
        const response = await listPublicNotebooks({ page: 1, size: 9, sort: 'hot' })
        setItems(response.items)
      } catch (err) {
        setError(getApiErrorMessage(err))
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [])

  return (
    <div className="public">
      {contextHolder}
      <div className="public__header">
        <Title level={2}>公开笔记本</Title>
        <Paragraph>展示审核通过的公开笔记本。</Paragraph>
      </div>
      {loading ? (
        <Spin size="large" />
      ) : (
        <>
          {error ? <Paragraph className="public__error">{error}</Paragraph> : null}
          {items.length === 0 ? (
            <Empty description="暂无公开笔记本" />
          ) : (
            <List
              className="public__grid"
              grid={{ gutter: 16, xs: 1, sm: 2, md: 3 }}
              dataSource={items}
              renderItem={(item) => (
                <List.Item>
                  <Card className="public__card" title={item.title}>
                    <Paragraph className="public__card-desc">
                      {item.description || '暂无简介。'}
                    </Paragraph>
                    <div className="public__card-meta">
                      <span>作者 {item.owner}</span>
                      <span>{item.cloneCount ?? 0} 次克隆</span>
                    </div>
                    <div className="public__card-tags">
                      <Tag color="orange">难度 {item.difficultyLevel ?? 1}</Tag>
                      <Tag color="green">{item.averageRating ?? 0} 分</Tag>
                    </div>
                    <div className="public__card-actions">
                      <Button
                        size="small"
                        onClick={async () => {
                          if (!accessToken) {
                            navigate('/login')
                            return
                          }
                          try {
                            setCloningId(item.id)
                            const cloned = await clonePublicNotebook(item.id)
                            messageApi.success('已克隆到我的笔记本')
                            navigate(`/notebooks/${cloned.id}`)
                          } catch (err) {
                            if (isUnauthorized(err)) {
                              navigate('/login')
                              return
                            }
                            messageApi.error(getApiErrorMessage(err))
                          } finally {
                            setCloningId(null)
                          }
                        }}
                        loading={cloningId === item.id}
                      >
                        克隆
                      </Button>
                    </div>
                  </Card>
                </List.Item>
              )}
            />
          )}
        </>
      )}
      <Button className="public__back" onClick={() => navigate('/')}>
        返回首页
      </Button>
    </div>
  )
}
