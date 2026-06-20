import { api } from "./client"
import type {
  ConversationDetail,
  ConversationSummary,
  MessageResponse,
  SendMessageRequest,
} from "@/types"

export const chatApi = {
  createConversation: (title?: string) =>
    api.post<ConversationDetail>("/chat/conversations", { title }).then((r) => r.data),

  listConversations: () =>
    api.get<ConversationSummary[]>("/chat/conversations").then((r) => r.data),

  getConversation: (id: string) =>
    api.get<ConversationDetail>(`/chat/conversations/${id}`).then((r) => r.data),

  deleteConversation: (id: string) => api.delete<void>(`/chat/conversations/${id}`),

  sendMessage: (request: SendMessageRequest) =>
    api.post<MessageResponse>("/chat/messages", request).then((r) => r.data),
}
