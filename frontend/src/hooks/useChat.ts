import { useState, useCallback, useEffect } from "react"
import { chatApi } from "@/api/chat"
import { extractErrorMessage } from "@/api/client"
import type { ChatMessage, InputMode, ConversationSummary } from "@/types"

function generateId() {
  return Math.random().toString(36).slice(2, 10)
}

export function useChat() {
  const [conversationId, setConversationId] = useState<string | null>(null)
  const [conversations, setConversations] = useState<ConversationSummary[]>([])
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  // Carrega lista de conversas ao montar
  useEffect(() => {
    chatApi.listConversations().then(setConversations).catch(() => {})
  }, [])

  const ensureConversation = useCallback(async (): Promise<string> => {
    if (conversationId) return conversationId
    const conversation = await chatApi.createConversation()
    setConversationId(conversation.id)
    return conversation.id
  }, [conversationId])

  const loadConversation = useCallback(async (id: string) => {
    setIsLoading(true)
    try {
      const detail = await chatApi.getConversation(id)
      setConversationId(detail.id)
      setMessages(
        detail.messages.map((m) => ({
          id: m.id,
          role: m.role === "USER" ? "user" : "assistant",
          content: m.content,
          inputMode: (m.inputMode ?? "TEXT") as InputMode,
          timestamp: new Date(m.createdAt),
          translationPT: m.translationPt ?? undefined,
          translationGloss: m.translationGloss ?? undefined,
          vilibrasUrl: m.vlibrasUrl ?? undefined,
        }))
      )
    } catch {
      setError("Não foi possível carregar a conversa.")
    } finally {
      setIsLoading(false)
    }
  }, [])

  const sendMessage = useCallback(
    async (content: string, inputMode: InputMode = "TEXT", mediaFile?: File) => {
      if (!content.trim() && !mediaFile) return
      setError(null)

      const userMessage: ChatMessage = {
        id: generateId(),
        role: "user",
        content: content.trim() || (mediaFile ? `[${mediaFile.name}]` : ""),
        inputMode,
        timestamp: new Date(),
      }
      setMessages((prev) => [...prev, userMessage])
      setIsLoading(true)

      try {
        const convId = await ensureConversation()

        let mediaBase64: string | undefined
        let mediaType: string | undefined
        if (mediaFile) {
          mediaBase64 = await fileToBase64(mediaFile)
          mediaType = mediaFile.type
        }

        const response = await chatApi.sendMessage({
          conversationId: convId,
          content: content.trim(),
          inputMode,
          mediaBase64,
          mediaType,
        })

        const assistantMessage: ChatMessage = {
          id: generateId(),
          role: "assistant",
          content: response.message,
          inputMode: "TEXT",
          timestamp: new Date(),
          translationPT: response.translationPT ?? undefined,
          translationGloss: response.translationGloss ?? undefined,
          vilibrasUrl: response.vilibrasUrl ?? undefined,
        }
        setMessages((prev) => [...prev, assistantMessage])

        // Atualiza lista de conversas (nova conversa ou updatedAt mudou)
        chatApi.listConversations().then(setConversations).catch(() => {})
      } catch (err) {
        setError(extractErrorMessage(err))
        setMessages((prev) => [
          ...prev,
          {
            id: generateId(),
            role: "assistant",
            content: "Desculpe, ocorreu um erro. Tente novamente.",
            inputMode: "TEXT",
            timestamp: new Date(),
          },
        ])
      } finally {
        setIsLoading(false)
      }
    },
    [ensureConversation]
  )

  const startNewConversation = useCallback(() => {
    setConversationId(null)
    setMessages([])
    setError(null)
  }, [])

  return {
    messages,
    conversations,
    conversationId,
    isLoading,
    error,
    sendMessage,
    loadConversation,
    startNewConversation,
  }
}

async function fileToBase64(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve((reader.result as string).split(",")[1])
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}
