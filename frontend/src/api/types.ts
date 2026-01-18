export type ApiResponse<T> = {
  code: number
  message: string
  data: T
}

export type PageResponse<T> = {
  total: number
  page: number
  size: number
  items: T[]
}

export type TokenResponse = {
  accessToken: string
  refreshToken: string
}

export type UserProfile = {
  id: string
  username: string
  email: string
  role: string
  createdAt: string
  lastLoginAt: string | null
}

export type LoginRequest = {
  username: string
  password: string
}

export type RegisterRequest = {
  invitationCode: string
  username: string
  email: string
  password: string
  confirmPassword: string
}

export type PublicNotebookSummary = {
  id: string
  title: string
  description: string | null
  coverImageUrl: string | null
  owner: string
  difficultyLevel: number | null
  categories: string[]
  viewCount: number
  cloneCount: number
  averageRating: number | null
  ratingCount: number | null
  hotScore: number | null
  isPublic: boolean
  createdAt: string
}

export type NotebookSummary = {
  id: string
  title: string
  description: string | null
  owner: string
  isPublic: boolean
  publicApproved: boolean | null
  filePath: string | null
  originalFilename: string | null
  tags: string[]
  createdAt: string
  updatedAt: string | null
  fileExists: boolean
  analyzed: boolean
}

export type NotebookDetail = {
  id: string
  title: string
  description: string | null
  owner: string
  isPublic: boolean
  publicApproved: boolean | null
  publicReviewNote: string | null
  filePath: string | null
  originalFilename: string | null
  fileSize: number
  tags: string[]
  categories: string[]
  coverImageUrl: string | null
  createdAt: string
  updatedAt: string | null
  fileExists: boolean
  analyzed: boolean
}

export type ChapterSummary = {
  id: string
  order: number
  title: string
  summary: string | null
  sentenceCount: number
  quizCount: number
  difficultyLevel: number
  completed: boolean
}

export type Sentence = {
  sentenceEn: string
  sentenceCn: string
  difficulty: number
  vocabulary: string[]
}

export type Quiz = {
  question: string
  answer: string
}

export type ChapterDetail = {
  id: string
  title: string
  summary: string | null
  sentences: Sentence[]
  quizzes: Quiz[]
}

export type UpdateNotebookRequest = {
  title?: string
  description?: string
  tags?: string[]
  categories?: string[]
  isPublic?: boolean
  coverImageUrl?: string
}
