import axios from 'axios'
import type { ApiResponse } from './types'
import { getStoredAccessToken, getStoredRefreshToken, useAuthStore } from '../store/auth'

// 正在进行的刷新请求
let refreshingPromise: Promise<string> | null = null

const client = axios.create({
  baseURL: '/api',
})

// 请求拦截器：添加访问令牌
client.interceptors.request.use((config) => {
  const token = getStoredAccessToken()
  if (token) {
    config.headers = {
      ...config.headers,
      Authorization: `Bearer ${token}`,
    }
  }
  return config
})

// 响应拦截器：处理 401 并刷新令牌
client.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config as typeof error.config & { _retry?: boolean }

    // 如果是 401 错误且不是刷新令牌的请求
    if (error.response?.status === 401 && !originalRequest._retry && !originalRequest.url?.endsWith('/auth/refresh')) {
      originalRequest._retry = true

      try {
        // 如果没有正在进行的刷新请求，则发起新的刷新
        if (!refreshingPromise) {
          const refreshToken = getStoredRefreshToken()
          if (!refreshToken) {
            throw new Error('No refresh token available')
          }

          refreshingPromise = refreshAccessToken(refreshToken)
        }

        // 等待刷新完成
        const newAccessToken = await refreshingPromise

        // 重试原始请求
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`
        return client(originalRequest)
      } catch (refreshError) {
        // 刷新失败，清除令牌并跳转登录
        useAuthStore.getState().clearTokens()
        window.location.href = '/login'
        return Promise.reject(refreshError)
      } finally {
        refreshingPromise = null
      }
    }

    return Promise.reject(error)
  }
)

// 刷新访问令牌
async function refreshAccessToken(refreshToken: string): Promise<string> {
  const { data } = await axios.post<ApiResponse<{ accessToken: string; refreshToken: string }>>(
    '/auth/refresh',
    { refreshToken }
  )
  const tokens = data.data
  useAuthStore.getState().setTokens(tokens.accessToken, tokens.refreshToken)
  return tokens.accessToken
}

export const getApiErrorMessage = (error: unknown) => {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as ApiResponse<unknown> | undefined
    return data?.message ?? error.message
  }
  if (error instanceof Error) {
    return error.message
  }
  return '请求失败'
}

export const isUnauthorized = (error: unknown) =>
  axios.isAxiosError(error) && error.response?.status === 401

export default client
