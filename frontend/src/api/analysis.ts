import client from './client'
import type { ApiResponse, ChapterDetail, ChapterSummary } from './types'

export const listNotebookChapters = async (notebookId: string) => {
  const { data } = await client.get<ApiResponse<ChapterSummary[]>>(
    `/notebooks/${notebookId}/chapters`,
  )
  return data.data
}

export const getChapterDetail = async (chapterId: string) => {
  const { data } = await client.get<ApiResponse<ChapterDetail>>(`/chapters/${chapterId}`)
  return data.data
}
