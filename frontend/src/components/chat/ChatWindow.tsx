import { useEffect, useRef, useState } from "react"
import { MessageBubble } from "./MessageBubble"
import { InputBar } from "./InputBar"
import type { ChatMessage, InputMode } from "@/types"

interface ChatWindowProps {
  messages: ChatMessage[]
  isLoading: boolean
  onSend: (content: string, mode: InputMode, file?: File) => void
  onMenuOpen: () => void
}

const SUGGESTIONS = [
  "Como dizer \"com licença\"?",
  "EU TRABALHAR MUITO CANSADO",
  "Qual o sinal de \"obrigado\"?",
  "VOCÊ GOSTAR COMER O QUÊ?",
]

function IconMenu() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
      <line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="18" x2="21" y2="18"/>
    </svg>
  )
}
function IconHand() {
  return (
    // Simple hand/sign language icon
    <svg width="32" height="32" viewBox="0 0 24 24" fill="currentColor">
      <path d="M21 7c0-1.1-.9-2-2-2s-2 .9-2 2v4.29L12.24 6H11c-1.1 0-2 .9-2 2v7H7v-5c0-1.1-.9-2-2-2s-2 .9-2 2v7c0 3.31 2.69 6 6 6h4.62C15.38 23 17 21.38 17 19.38V10h2c1.1 0 2-.9 2-2V7Z"/>
    </svg>
  )
}

export function ChatWindow({ messages, isLoading, onSend, onMenuOpen }: ChatWindowProps) {
  const bottomRef = useRef<HTMLDivElement>(null)
  const [responseFormat, setResponseFormat] = useState<"TEXT" | "IMAGE" | "AVATAR">("TEXT")

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" })
  }, [messages, isLoading])

  return (
    <main className="flex-1 flex flex-col h-full bg-surface relative pt-16 md:pt-0">
      {/* Mobile TopAppBar */}
      <header className="md:hidden fixed top-0 left-0 w-full z-20 flex justify-between items-center px-4 h-16 bg-surface shadow-sm border-b border-outline-variant/20">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 rounded-lg flex items-center justify-center overflow-hidden flex-shrink-0">
            <img alt="LibrasSign Logo" className="w-full h-full object-contain" src="/logo.png" />
          </div>
          <span className="font-bold text-primary text-lg">LibrasSign</span>
        </div>
        <button onClick={onMenuOpen} className="text-on-surface-variant flex items-center justify-center w-10 h-10 rounded-full hover:bg-surface-variant md:hidden">
          <IconMenu />
        </button>
      </header>

      {/* Main Header (Desktop) */}
      <header className="h-14 flex items-center justify-between px-6 border-b border-outline-variant/20 flex-shrink-0 bg-surface/80 backdrop-blur-md z-10 hidden md:flex">
        <h1 className="font-bold text-lg text-on-surface">LibrasSign</h1>
        <div className="flex items-center gap-2 px-3 py-1.5 rounded-full bg-surface-container-low border border-outline-variant/20">
          <div className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></div>
          <span className="text-[13px] text-on-surface-variant">Microserviços ativos</span>
        </div>
      </header>

      {/* Response Format Selector */}
      <div className="hidden md:flex items-center justify-center py-2.5 bg-surface border-b border-outline-variant/20">
        <div className="flex items-center gap-4">
          <span className="text-sm text-on-surface-variant/70">Exibir resposta como:</span>
          <div className="flex p-1 bg-surface-container-low rounded-xl border border-outline-variant/30">
            <button 
              onClick={() => setResponseFormat("TEXT")}
              className={`px-5 py-1.5 rounded-lg text-sm transition-all ${responseFormat === "TEXT" ? "bg-primary text-on-primary font-medium shadow-sm" : "text-on-surface-variant hover:text-primary"}`}
            >
              Texto
            </button>
            <button 
              onClick={() => setResponseFormat("IMAGE")}
              className={`px-5 py-1.5 rounded-lg text-sm transition-all ${responseFormat === "IMAGE" ? "bg-primary text-on-primary font-medium shadow-sm" : "text-on-surface-variant hover:text-primary"}`}
            >
              Imagem/GIF
            </button>
            <button 
              onClick={() => setResponseFormat("AVATAR")}
              className={`px-5 py-1.5 rounded-lg text-sm transition-all ${responseFormat === "AVATAR" ? "bg-primary text-on-primary font-medium shadow-sm" : "text-on-surface-variant hover:text-primary"}`}
            >
              Avatar
            </button>
          </div>
        </div>
      </div>

      {/* Chat Area (Scrollable) */}
      <div className="flex-1 overflow-y-auto flex flex-col relative w-full items-center px-4">
        {messages.length === 0 ? (
          <EmptyState onSuggestionClick={(text) => onSend(text, "TEXT")} />
        ) : (
          <div className="w-full max-w-4xl mx-auto py-6 space-y-6 flex flex-col">
            {messages.map((msg) => (
              <MessageBubble key={msg.id} message={msg} />
            ))}

            {isLoading && (
              <div className="flex gap-3">
                <div className="w-8 h-8 rounded-lg flex items-center justify-center overflow-hidden flex-shrink-0">
                  <img alt="LibrasSign Logo" className="w-full h-full object-contain" src="/logo.png" />
                </div>
                <div className="flex items-center gap-1 px-4 py-3 rounded-2xl rounded-tl-sm bg-surface-container-lowest border border-outline-variant/40">
                  <span className="w-2 h-2 rounded-full bg-outline-variant animate-bounce [animation-delay:0ms]" />
                  <span className="w-2 h-2 rounded-full bg-outline-variant animate-bounce [animation-delay:150ms]" />
                  <span className="w-2 h-2 rounded-full bg-outline-variant animate-bounce [animation-delay:300ms]" />
                </div>
              </div>
            )}
            {/* Spacer so messages don't hide behind the floating InputBar */}
            <div ref={bottomRef} className="h-52 w-full flex-shrink-0" />
          </div>
        )}
        {messages.length === 0 && <div ref={bottomRef} />}
      </div>

      <InputBar onSend={onSend} isLoading={isLoading} />
    </main>
  )
}

function EmptyState({ onSuggestionClick }: { onSuggestionClick: (text: string) => void }) {
  return (
    <div className="w-full max-w-3xl mx-auto flex flex-col items-center justify-center min-h-full p-8 pb-64 my-auto">
      {/* Icon */}
      <div className="w-20 h-20 rounded-2xl bg-surface flex items-center justify-center mb-6 shadow-[0_8px_32px_rgba(130,51,255,0.15)] ring-1 ring-primary/10 overflow-hidden">
        <img alt="LibrasSign Logo" className="w-full h-full object-contain animate-bounce" src="/logo.png" />
      </div>
      <h2 className="font-bold text-2xl text-on-surface mb-3 text-center">Olá! Sou o LibrasSign</h2>
      <p className="text-base text-on-surface-variant text-center max-w-lg mb-12 leading-relaxed">
        Posso traduzir entre Libras e português, identificar sinais em imagens e ajudar você a aprender Libras.
      </p>

      {/* Suggestion Cards Grid */}
      <div className="w-full grid grid-cols-1 md:grid-cols-2 gap-4">
        <button
          onClick={() => onSuggestionClick(SUGGESTIONS[0])}
          className="bg-surface-container-lowest border border-outline-variant/40 rounded-xl p-5 text-left hover:bg-surface-container-low hover:border-primary/30 transition-all hover:shadow-[0_4px_20px_rgba(130,51,255,0.05)] group"
        >
          <span className="text-sm text-on-surface block group-hover:text-primary transition-colors">{SUGGESTIONS[0]}</span>
        </button>
        <button
          onClick={() => onSuggestionClick(SUGGESTIONS[1])}
          className="bg-surface-container-lowest border border-outline-variant/40 rounded-xl p-5 text-left hover:bg-surface-container-low hover:border-primary/30 transition-all hover:shadow-[0_4px_20px_rgba(130,51,255,0.05)] group"
        >
          <span className="text-sm text-on-surface block group-hover:text-primary transition-colors uppercase tracking-wide">{SUGGESTIONS[1]}</span>
          <span className="text-xs text-on-surface-variant mt-1.5 block">Traduzir esta glosa para português</span>
        </button>
        <button
          onClick={() => onSuggestionClick(SUGGESTIONS[2])}
          className="bg-surface-container-lowest border border-outline-variant/40 rounded-xl p-5 text-left hover:bg-surface-container-low hover:border-primary/30 transition-all hover:shadow-[0_4px_20px_rgba(130,51,255,0.05)] group"
        >
          <span className="text-sm text-on-surface block group-hover:text-primary transition-colors">{SUGGESTIONS[2]}</span>
        </button>
        <button
          onClick={() => onSuggestionClick(SUGGESTIONS[3])}
          className="bg-surface-container-lowest border border-outline-variant/40 rounded-xl p-5 text-left hover:bg-surface-container-low hover:border-primary/30 transition-all hover:shadow-[0_4px_20px_rgba(130,51,255,0.05)] group"
        >
          <span className="text-sm text-on-surface block group-hover:text-primary transition-colors uppercase tracking-wide">{SUGGESTIONS[3]}</span>
          <span className="text-xs text-on-surface-variant mt-1.5 block">O que isso significa?</span>
        </button>
      </div>
    </div>
  )
}
