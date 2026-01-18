import client from './client'
import type {
  ApiResponse,
  LoginRequest,
  RegisterRequest,
  TokenResponse,
  UserProfile,
} from './types'

export const login = async (payload: LoginRequest) => {
  const { data } = await client.post<ApiResponse<TokenResponse>>('/auth/login', payload)
  return data.data
}

export const register = async (payload: RegisterRequest) => {
  const { data } = await client.post<ApiResponse<TokenResponse>>('/auth/register', payload)
  return data.data
}

export const getCurrentUser = async () => {
  const { data } = await client.get<ApiResponse<UserProfile>>('/auth/me')
  return data.data
}

export const refreshTokens = async (refreshToken: string) => {
  const { data } = await client.post<ApiResponse<TokenResponse>>('/auth/refresh', { refreshToken })
  return data.data
}
