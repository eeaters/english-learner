import { Button, Card, Empty, List, Spin, Tag, Typography, message } from 'antd'
import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getChapterDetail, listNotebookChapters } from '../api/analysis'
import { getApiErrorMessage, isUnauthorized } from '../api/client'
import { getNotebookDetail, updateNotebook } from '../api/notebooks'
import type { ChapterDetail, ChapterSummary, NotebookDetail } from '../api/types'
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

export default function NotebookDetailPage() {
  const { id } = useParams<{ id: string }>()
  const [notebook, setNotebook] = useState<NotebookDetail | null>(null)
  const [chapters, setChapters] = useState<ChapterSummary[]>([])
  const [selectedChapterId, setSelectedChapterId] = useState<string | null>(null)
  const [chapterDetail, setChapterDetail] = useState<ChapterDetail | null>(null)
  const [loadingNotebook, setLoadingNotebook] = useState(true)
  const [loadingChapters, setLoadingChapters] = useState(true)
  const [loadingChapterDetail, setLoadingChapterDetail] = useState(false)
  const [updatingVisibility, setUpdatingVisibility] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [messageApi, contextHolder] = message.useMessage()
  const navigate = useNavigate()
  const clearTokens = useAuthStore((state) => state.clearTokens)

  useEffect(() => {
    const load = async () => {
      if (!id) {
        return
      }
      try {
        setLoadingNotebook(true)
        const data = await getNotebookDetail(id)
        setNotebook(data)
      } catch (err) {
        if (isUnauthorized(err)) {
          clearTokens()
          navigate('/login')
          return
        }
        setError(getApiErrorMessage(err))
      } finally {
        setLoadingNotebook(false)
      }

      try {
        setLoadingChapters(true)
        const chapterList = await listNotebookChapters(id)
        setChapters(chapterList)
        setSelectedChapterId(chapterList[0]?.id ?? null)
      } catch (err) {
        if (isUnauthorized(err)) {
          clearTokens()
          navigate('/login')
          return
        }
        setError(getApiErrorMessage(err))
      } finally {
        setLoadingChapters(false)
      }
    }

    load()
  }, [clearTokens, id, navigate])

  useEffect(() => {
    const loadChapter = async () => {
      if (!selectedChapterId) {
        setChapterDetail(null)
        return
      }
      try {
        setLoadingChapterDetail(true)
        const detail = await getChapterDetail(selectedChapterId)
        setChapterDetail(detail)
      } catch (err) {
        if (isUnauthorized(err)) {
          clearTokens()
          navigate('/login')
          return
        }
        setError(getApiErrorMessage(err))
      } finally {
        setLoadingChapterDetail(false)
      }
    }

    loadChapter()
  }, [clearTokens, navigate, selectedChapterId])

  const title = useMemo(() => notebook?.title ?? '笔记本', [notebook])
  const isPublicApproved = notebook?.isPublic && notebook?.publicApproved
  const isPending = notebook?.isPublic && !notebook?.publicApproved

  const handleVisibilityToggle = async () => {
    if (!notebook) {
      return
    }
    try {
      setUpdatingVisibility(true)
      const updated = await updateNotebook(notebook.id, { isPublic: !notebook.isPublic })
      setNotebook(updated)
      messageApi.success(!notebook.isPublic ? '公开申请已提交审核' : '笔记本已设为私密')
    } catch (err) {
      if (isUnauthorized(err)) {
        clearTokens()
        navigate('/login')
        return
      }
      messageApi.error(getApiErrorMessage(err))
    } finally {
      setUpdatingVisibility(false)
    }
  }

  return (
    <div className="notebook">
      {contextHolder}
      <div className="notebook__nav">
        <Button onClick={() => navigate('/notebooks')}>返回我的笔记本</Button>
      </div>

      {error ? <Paragraph className="notebook__error">{error}</Paragraph> : null}

      <Card className="notebook__hero" bordered={false}>
        {loadingNotebook ? (
          <Spin />
        ) : notebook ? (
          <div className="notebook__hero-content">
            <div>
              <Title level={2}>{title}</Title>
              <Paragraph>{notebook.description || '暂无简介。'}</Paragraph>
              <div className="notebook__meta">
                {notebook.isPublic ? (
                  <Tag color={isPublicApproved ? 'green' : 'orange'}>
                    {isPublicApproved ? '公开' : '待审核'}
                  </Tag>
                ) : (
                  <Tag color="default">私密</Tag>
                )}
                <Tag>{notebook.analyzed ? '已分析' : '待分析'}</Tag>
                <Tag>{notebook.fileExists ? '已上传文件' : '未上传文件'}</Tag>
              </div>
            </div>
            <div className="notebook__stats">
              <div>
                <Text type="secondary">作者</Text>
                <strong>{notebook.owner}</strong>
              </div>
              <div>
                <Text type="secondary">创建时间</Text>
                <strong>{formatDate(notebook.createdAt)}</strong>
              </div>
              <div>
                <Text type="secondary">更新时间</Text>
                <strong>{formatDate(notebook.updatedAt)}</strong>
              </div>
              <div className="notebook__actions">
                <Button onClick={handleVisibilityToggle} loading={updatingVisibility}>
                  {notebook.isPublic ? '设为私密' : '申请公开审核'}
                </Button>
                {isPending && notebook.publicReviewNote ? (
                  <Text type="secondary">审核备注：{notebook.publicReviewNote}</Text>
                ) : null}
              </div>
            </div>
          </div>
        ) : (
          <Empty description="未找到笔记本" />
        )}
      </Card>

      <div className="notebook__layout">
        <Card className="notebook__sidebar" title="章节" bordered={false}>
          {loadingChapters ? (
            <Spin />
          ) : chapters.length === 0 ? (
            <Empty description="暂无章节" />
          ) : (
            <List
              dataSource={chapters}
              renderItem={(chapter) => (
                <List.Item
                  className={
                    chapter.id === selectedChapterId
                      ? 'notebook__chapter notebook__chapter--active'
                      : 'notebook__chapter'
                  }
                  onClick={() => setSelectedChapterId(chapter.id)}
                >
                  <div>
                    <Text className="notebook__chapter-title">{chapter.title}</Text>
                    <Text type="secondary" className="notebook__chapter-meta">
                      {chapter.sentenceCount} 句 - {chapter.quizCount} 题
                    </Text>
                  </div>
                  <Tag color={chapter.completed ? 'green' : 'orange'}>
                    {chapter.completed ? '已完成' : '进行中'}
                  </Tag>
                </List.Item>
              )}
            />
          )}
        </Card>

        <Card className="notebook__detail" title="章节详情" bordered={false}>
          {loadingChapterDetail ? (
            <Spin />
          ) : chapterDetail ? (
            <div className="notebook__detail-body">
              <Title level={4}>{chapterDetail.title}</Title>
              <Paragraph>{chapterDetail.summary || '暂无摘要。'}</Paragraph>
              <div className="notebook__section">
                <Title level={5}>学习句子</Title>
                <List
                  dataSource={chapterDetail.sentences}
                  renderItem={(sentence) => (
                    <List.Item className="notebook__sentence">
                      <div>
                        <Text strong>{sentence.sentenceEn}</Text>
                        <Paragraph type="secondary">{sentence.sentenceCn}</Paragraph>
                        <div className="notebook__vocab">
                          {sentence.vocabulary.map((word) => (
                            <Tag key={word}>{word}</Tag>
                          ))}
                        </div>
                      </div>
                    </List.Item>
                  )}
                />
              </div>
              <div className="notebook__section">
                <Title level={5}>小测验</Title>
                <List
                  dataSource={chapterDetail.quizzes}
                  renderItem={(quiz) => (
                    <List.Item className="notebook__quiz">
                      <div>
                        <Text strong>{quiz.question}</Text>
                        <Paragraph type="secondary">答案：{quiz.answer}</Paragraph>
                      </div>
                    </List.Item>
                  )}
                />
              </div>
            </div>
          ) : (
            <Empty description="选择章节查看详情" />
          )}
        </Card>
      </div>
    </div>
  )
}
