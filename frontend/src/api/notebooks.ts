import client from './client'
import type {
  ApiResponse,
  NotebookDetail,
  NotebookSummary,
  PageResponse,
  PublicNotebookSummary,
  UpdateNotebookRequest,
} from './types'

type PublicNotebookQuery = {
  page?: number
  size?: number
  keyword?: string
  category?: string
  difficulty?: number
  sort?: 'latest' | 'hot' | 'mostCloned' | 'highestRated'
}

export const listPublicNotebooks = async (query: PublicNotebookQuery) => {
  const { data } = await client.get<ApiResponse<PageResponse<PublicNotebookSummary>>>(
    '/notebooks/public',
    { params: query },
  )
  return data.data
}

type MyNotebookQuery = {
  page?: number
  size?: number
  keyword?: string
  tag?: string
  sortBy?: string
  sortOrder?: 'asc' | 'desc'
}

export const listMyNotebooks = async (query: MyNotebookQuery) => {
  const { data } = await client.get<ApiResponse<PageResponse<NotebookSummary>>>('/notebooks', {
    params: query,
  })
  return data.data
}

export const getNotebookDetail = async (id: string) => {
  const { data } = await client.get<ApiResponse<NotebookDetail>>(`/notebooks/${id}`)
  return data.data
}

export const updateNotebook = async (id: string, payload: UpdateNotebookRequest) => {
  const { data } = await client.put<ApiResponse<NotebookDetail>>(`/notebooks/${id}`, payload)
  return data.data
}

export const clonePublicNotebook = async (id: string, newTitle?: string) => {
  const { data } = await client.post<ApiResponse<NotebookDetail>>(`/notebooks/public/${id}/clone`, {
    newTitle,
  })
  return data.data
}
