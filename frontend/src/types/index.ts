export type MessageRole = "USER" | "ASSISTANT"
export type InputMode = "TEXT" | "IMAGE" | "VIDEO" | "AUDIO" | "FILE"

export interface User {
  id: string
  name: string
  email: string
  role: "USER" | "ADMIN"
  createdAt: string
}

export interface AuthResponse {
  user: User
  accessToken: string
  refreshToken: string
  tokenType: string
}

export interface MessageDetail {
  id: string
  role: MessageRole
  content: string
  inputMode: InputMode | null
  translationPt: string | null
  translationGloss: string | null
  vlibrasUrl: string | null
  createdAt: string
}

export interface ConversationDetail {
  id: string
  title: string
  messages: MessageDetail[]
  createdAt: string
}

export interface ConversationSummary {
  id: string
  title: string
  lastMessage: string
  updatedAt: string
}

export interface SendMessageRequest {
  conversationId: string
  content: string
  inputMode: InputMode
  mediaBase64?: string
  mediaType?: string
}

export interface MessageResponse {
  message: string
  translationPT: string | null
  translationGloss: string | null
  vilibrasUrl: string | null
  provider: string
}

export interface ApiErrorResponse {
  timestamp: string
  status: number
  error: string
  message: string
  path: string
  fieldErrors?: Record<string, string>
}

// Tipo usado internamente pelo componente de chat (mistura user+assistant em uma lista única)
export interface ChatMessage {
  id: string
  role: "user" | "assistant"
  content: string
  inputMode: InputMode
  timestamp: Date
  translationPT?: string
  translationGloss?: string
  vilibrasUrl?: string
}
