import type { ConversationSummary } from "@/types"

function IconClose() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
      <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
    </svg>
  )
}
function IconPlus() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
      <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
    </svg>
  )
}
import { useState } from "react"
import { useAuth } from "@/hooks/useAuth"

interface SidebarProps {
  conversations: ConversationSummary[]
  activeConversationId: string | null
  onSelectConversation: (id: string) => void
  onNewChat: () => void
  isOpen: boolean
  onClose: () => void
}

export function Sidebar({
  conversations,
  activeConversationId,
  onSelectConversation,
  onNewChat,
  isOpen,
  onClose,
}: SidebarProps) {
  const { user, logout } = useAuth()
  const [userMenuOpen, setUserMenuOpen] = useState(false)

  return (
    <>
      {isOpen && (
        <div className="fixed inset-0 bg-black/30 z-20 md:hidden" onClick={onClose} />
      )}
      
      <aside className={[
        "fixed md:relative inset-y-0 left-0 z-30 w-64 h-full flex flex-col bg-surface-container-low border-r border-outline-variant/30 flex-shrink-0 pt-0 transition-transform duration-200 ease-in-out",
        isOpen ? "translate-x-0" : "-translate-x-full md:translate-x-0"
      ].join(" ")}>
        {/* Logo Area */}
        <div className="h-16 flex items-center px-6 gap-3 flex-shrink-0">
          <div className="w-8 h-8 rounded-lg flex items-center justify-center overflow-hidden flex-shrink-0">
            <img alt="LibrasSign Logo" className="w-full h-full object-contain" src="/logo.png" />
          </div>
          <span className="font-label-lg text-label-lg text-on-surface font-bold">LibrasSign</span>
          
          <button onClick={onClose} className="md:hidden ml-auto p-1.5 rounded text-on-surface-variant hover:bg-surface-variant">
            <IconClose />
          </button>
        </div>

        {/* New Chat Action */}
        <div className="px-4 py-2">
          <button 
            onClick={() => { onNewChat(); onClose() }}
            className="w-full flex items-center gap-2 px-4 py-3 bg-surface border border-outline-variant/50 rounded-xl hover:bg-surface-variant transition-colors group cursor-pointer shadow-sm active:scale-[0.98]">
            <span className="text-on-surface-variant group-hover:text-primary transition-colors"><IconPlus /></span>
            <span className="font-label-md text-label-md text-on-surface group-hover:text-primary transition-colors">Nova conversa</span>
          </button>
        </div>

        {/* Chat History List */}
        <div className="flex-1 overflow-y-auto mt-4 px-4 pb-4">
          <div className="font-label-md text-[11px] font-semibold tracking-wider text-outline uppercase mb-3 pl-2">Conversas</div>
          <div className="flex flex-col gap-1">
            {conversations.length === 0 && (
              <div className="px-2 py-3 text-sm text-on-surface-variant/70 italic">
                  Nenhuma conversa ainda
              </div>
            )}
            {conversations.map((conv) => (
              <button
                key={conv.id}
                onClick={() => { onSelectConversation(conv.id); onClose() }}
                className={[
                  "w-full text-left px-3 py-2 font-body-md text-[15px] rounded-lg truncate transition-colors",
                  activeConversationId === conv.id
                    ? "bg-surface-variant text-on-surface font-medium"
                    : "text-on-surface-variant hover:bg-surface-variant/50",
                ].join(" ")}
              >
                {conv.title}
              </button>
            ))}
          </div>
        </div>

        {/* User Profile Area */}
        <div className="p-4 border-t border-outline-variant/30 mt-auto bg-surface-container-low relative">
          {/* Dropdown Menu */}
          {userMenuOpen && (
            <div className="absolute bottom-full left-4 mb-2 w-[calc(100%-2rem)] bg-surface border border-outline-variant/30 rounded-xl shadow-lg overflow-hidden animate-in slide-in-from-bottom-2 fade-in duration-200 z-40">
              <div className="p-3 border-b border-outline-variant/20">
                <span className="block font-label-md text-sm text-on-surface font-semibold truncate">{user?.name ?? "Usuário"}</span>
                <span className="block font-body-sm text-xs text-on-surface-variant truncate">{user?.email ?? "usuario@email.com"}</span>
              </div>
              <div className="p-1">
                <button className="w-full text-left px-3 py-2 text-sm text-on-surface hover:bg-surface-variant rounded-lg transition-colors flex items-center gap-2">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"></path><circle cx="12" cy="12" r="3"></circle></svg>
                  Configurações
                </button>
              </div>
              <div className="p-1 border-t border-outline-variant/20">
                <button 
                  onClick={logout}
                  className="w-full text-left px-3 py-2 text-sm text-error hover:bg-error/10 rounded-lg transition-colors flex items-center gap-2"
                >
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line x1="21" y1="12" x2="9" y2="12"></line></svg>
                  Sair
                </button>
              </div>
            </div>
          )}

          <button 
            onClick={() => setUserMenuOpen(!userMenuOpen)}
            className="w-full flex items-center justify-between p-2 rounded-xl hover:bg-surface-variant transition-colors group cursor-pointer"
            title="Menu do Usuário"
          >
            <div className="flex items-center gap-3 overflow-hidden">
              <div className="w-8 h-8 rounded-full bg-secondary-container flex items-center justify-center text-on-secondary-container font-semibold text-sm flex-shrink-0">
                {user?.name?.charAt(0).toUpperCase() ?? "U"}
              </div>
              <span className="font-label-md text-label-md text-on-surface group-hover:text-primary transition-colors truncate">
                {user?.name ?? "Usuário"}
              </span>
            </div>
            <svg className={`text-outline group-hover:text-primary transition-transform ${userMenuOpen ? "rotate-180" : ""}`} width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><polyline points="6 9 12 15 18 9"></polyline></svg>
          </button>
        </div>
      </aside>
    </>
  )
}
