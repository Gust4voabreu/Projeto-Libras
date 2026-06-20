import { useState } from "react"
import { Sidebar } from "@/components/chat/Sidebar"
import { ChatWindow } from "@/components/chat/ChatWindow"
import { useChat } from "@/hooks/useChat"

export default function ChatPage() {
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const {
    messages,
    conversations,
    conversationId,
    isLoading,
    sendMessage,
    loadConversation,
    startNewConversation,
  } = useChat()

  return (
    <div className="bg-surface text-on-surface font-body-md h-screen w-full flex overflow-hidden antialiased">
      <Sidebar
        conversations={conversations}
        activeConversationId={conversationId}
        onSelectConversation={loadConversation}
        onNewChat={startNewConversation}
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
      />
      <ChatWindow
        messages={messages}
        isLoading={isLoading}
        onSend={sendMessage}
        onMenuOpen={() => setSidebarOpen(true)}
      />
    </div>
  )
}
