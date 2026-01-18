import { create } from 'zustand'

type AuthState = {
  accessToken: string | null
  refreshToken: string | null
  setTokens: (accessToken: string, refreshToken: string) => void
  clearTokens: () => void
  hydrate: () => void
}

const ACCESS_TOKEN_KEY = 'english-learner.accessToken'
const REFRESH_TOKEN_KEY = 'english-learner.refreshToken'

export const useAuthStore = create<AuthState>((set) => ({
  accessToken: null,
  refreshToken: null,
  setTokens: (accessToken, refreshToken) => {
    localStorage.setItem(ACCESS_TOKEN_KEY, accessToken)
    localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken)
    set({ accessToken, refreshToken })
  },
  clearTokens: () => {
    localStorage.removeItem(ACCESS_TOKEN_KEY)
    localStorage.removeItem(REFRESH_TOKEN_KEY)
    set({ accessToken: null, refreshToken: null })
  },
  hydrate: () => {
    const accessToken = localStorage.getItem(ACCESS_TOKEN_KEY)
    const refreshToken = localStorage.getItem(REFRESH_TOKEN_KEY)
    set({ accessToken, refreshToken })
  },
}))

export const getStoredAccessToken = () => localStorage.getItem(ACCESS_TOKEN_KEY)

export const getStoredRefreshToken = () => localStorage.getItem(REFRESH_TOKEN_KEY)
