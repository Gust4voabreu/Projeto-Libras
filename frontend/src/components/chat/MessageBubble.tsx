import { useState } from "react"
import type { ChatMessage } from "@/types"

interface MessageBubbleProps {
  message: ChatMessage
}

export function MessageBubble({ message }: MessageBubbleProps) {
  const isUser = message.role === "user"
  const [videoError, setVideoError] = useState(false)

  return (
    <div className={`flex gap-3 ${isUser ? "flex-row-reverse" : "flex-row"}`}>
      <div
        className={[
          "w-8 h-8 rounded-full flex-shrink-0 flex items-center justify-center text-xs font-semibold",
          isUser
            ? "bg-secondary-container text-on-secondary-container"
            : "bg-primary-container text-on-primary-container",
        ].join(" ")}
      >
        {isUser ? "Eu" : "LS"}
      </div>

      <div className={`flex flex-col gap-2 max-w-[85%] lg:max-w-[75%] ${isUser ? "items-end" : "items-start"}`}>
        <div
          className={[
            "px-4 py-2.5 font-body-md leading-relaxed",
            isUser
              ? "bg-primary text-on-primary rounded-2xl rounded-tr-sm"
              : "bg-surface-container-lowest border border-outline-variant/40 text-on-surface rounded-2xl rounded-tl-sm shadow-sm",
          ].join(" ")}
        >
          {message.content}
        </div>

        {message.translationPT && (
          <TranslationCard label="Português" content={message.translationPT} />
        )}

        {message.translationGloss && (
          <TranslationCard label="Gloss Libras" content={message.translationGloss} />
        )}

        {message.vilibrasUrl && !videoError && (
          <div className="rounded-xl overflow-hidden border border-outline-variant/30 bg-surface-container-lowest shadow-sm mt-2">
            <div className="flex items-center gap-1.5 px-3 py-1.5 bg-surface-container-low border-b border-outline-variant/20">
              <span className="w-1.5 h-1.5 rounded-full bg-primary" />
              <span className="font-label-md text-[11px] text-on-surface-variant uppercase tracking-wide">Avatar VLibras</span>
            </div>
            <video
              src={message.vilibrasUrl}
              controls
              autoPlay
              muted
              className="w-full max-w-sm"
              onError={() => setVideoError(true)}
            />
          </div>
        )}

        <span className="font-label-md text-[11px] text-on-surface-variant/70 px-1 mt-1">
          {message.timestamp.toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" })}
        </span>
      </div>
    </div>
  )
}

function TranslationCard({
  label,
  content,
}: {
  label: string
  content: string
}) {
  const [copied, setCopied] = useState(false)

  const handleCopy = () => {
    navigator.clipboard.writeText(content)
    setCopied(true)
    setTimeout(() => setCopied(false), 1500)
  }

  return (
    <div className="w-full rounded-xl border border-outline-variant/40 bg-surface-container-lowest shadow-[0_2px_8px_rgba(0,0,0,0.02)] overflow-hidden mt-1">
      <div className="flex items-center justify-between px-3 py-1.5 border-b border-outline-variant/20 bg-surface-container/30">
        <span className="font-label-md text-[11px] uppercase tracking-wide text-primary">
          {label}
        </span>
        <button
          onClick={handleCopy}
          className="font-label-md text-[11px] text-on-surface-variant hover:text-primary transition-colors flex items-center gap-1"
        >
          {copied ? "Copiado!" : (
            <>
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
                <rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
              </svg>
              Copiar
            </>
          )}
        </button>
      </div>
      <p className="px-3 py-2.5 font-body-md text-sm text-on-surface leading-relaxed">
        {content}
      </p>
    </div>
  )
}
