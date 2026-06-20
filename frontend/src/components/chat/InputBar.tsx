import { useState, useRef, useCallback } from "react"
import type { InputMode } from "@/types"

interface InputBarProps {
  onSend: (content: string, mode: InputMode, file?: File) => void
  isLoading: boolean
}

// SVG icons to avoid dependency on Material Symbols font loading
function IconText() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <polyline points="4 7 4 4 20 4 20 7"/><line x1="9" y1="20" x2="15" y2="20"/><line x1="12" y1="4" x2="12" y2="20"/>
    </svg>
  )
}
function IconImage() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/>
    </svg>
  )
}
function IconAttach() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="m21.44 11.05-9.19 9.19a6 6 0 0 1-8.49-8.49l8.57-8.57A4 4 0 1 1 18 8.84l-8.59 8.57a2 2 0 0 1-2.83-2.83l8.49-8.48"/>
    </svg>
  )
}
function IconVideo() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <polygon points="23 7 16 12 23 17 23 7"/><rect x="1" y="5" width="15" height="14" rx="2"/>
    </svg>
  )
}
function IconSend() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M12 19V5M5 12l7-7 7 7"/>
    </svg>
  )
}
function IconSpinner() {
  return (
    <svg className="animate-spin" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M21 12a9 9 0 1 1-6.219-8.56"/>
    </svg>
  )
}
function IconX() {
  return (
    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
      <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
    </svg>
  )
}

type ModeId = "TEXT" | "IMAGE"
const TEXT_MODES: { id: ModeId; label: string; icon: JSX.Element; accept?: string }[] = [
  { id: "TEXT", label: "Texto", icon: <IconText /> },
  { id: "IMAGE", label: "Imagem", icon: <IconImage />, accept: "image/*" },
]

export function InputBar({ onSend, isLoading }: InputBarProps) {
  const [mode, setMode] = useState<ModeId>("TEXT")
  const [text, setText] = useState("")
  const [file, setFile] = useState<File | null>(null)
  const fileInputRef = useRef<HTMLInputElement>(null)
  const imageInputRef = useRef<HTMLInputElement>(null)
  const textareaRef = useRef<HTMLTextAreaElement>(null)

  const handleSend = useCallback(() => {
    if (isLoading) return
    if (!text.trim() && !file) return
    onSend(text, mode as InputMode, file ?? undefined)
    setText("")
    setFile(null)
    if (textareaRef.current) {
      textareaRef.current.style.height = "auto"
    }
  }, [text, file, mode, onSend, isLoading])

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault()
      handleSend()
    }
  }

  const handleTextareaChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    setText(e.target.value)
    e.target.style.height = "auto"
    e.target.style.height = Math.min(e.target.scrollHeight, 200) + "px"
  }

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selected = e.target.files?.[0]
    if (selected) {
      setFile(selected)
      setMode("TEXT") // stay in text mode when attaching a generic file
    }
    e.target.value = ""
  }

  const handleImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selected = e.target.files?.[0]
    if (selected) {
      setFile(selected)
      setMode("IMAGE")
    }
    e.target.value = ""
  }

  const handleModeChange = (newMode: ModeId) => {
    if (newMode === "IMAGE") {
      setMode("IMAGE")
      setFile(null)
      setTimeout(() => imageInputRef.current?.click(), 50)
    } else {
      setMode(newMode)
      setFile(null)
    }
    setTimeout(() => textareaRef.current?.focus(), 50)
  }

  const canSend = !isLoading && (text.trim().length > 0 || file !== null)

  return (
    <div className="absolute bottom-0 left-0 w-full bg-gradient-to-t from-surface via-surface to-transparent pt-10 pb-6 px-4 flex flex-col items-center z-10 pointer-events-none">
      <div className="w-full max-w-4xl mx-auto bg-surface border border-outline-variant/50 rounded-2xl shadow-[0_8px_32px_rgba(0,0,0,0.04)] overflow-hidden focus-within:ring-2 focus-within:ring-primary/50 focus-within:border-primary transition-all duration-300 pointer-events-auto">

        {/* File preview bar */}
        {file && (
          <div className="px-4 py-2 border-b border-outline-variant/20 bg-surface-container-low flex items-center gap-2">
            <IconAttach />
            <span className="text-sm text-primary truncate flex-1">{file.name}</span>
            <button onClick={() => setFile(null)} className="text-on-surface-variant hover:text-error transition-colors p-0.5">
              <IconX />
            </button>
          </div>
        )}

        {/* Input Mode Tabs */}
        <div className="flex items-center gap-1 px-3 pt-2 pb-1 border-b border-outline-variant/20 bg-surface-container-low/50">
          {TEXT_MODES.map((m) => (
            <button
              key={m.id}
              onClick={() => handleModeChange(m.id)}
              className={[
                "px-3 py-1.5 rounded-full text-sm font-medium transition-colors flex items-center gap-1.5 flex-shrink-0",
                mode === m.id && !file
                  ? "bg-primary/10 text-primary"
                  : "text-on-surface-variant hover:bg-surface-variant"
              ].join(" ")}
            >
              {m.icon}
              {m.label}
            </button>
          ))}

          {/* Disabled Video button */}
          <button
            disabled
            className="px-3 py-1.5 rounded-full text-sm font-medium flex items-center gap-1.5 flex-shrink-0 text-on-surface-variant/35 cursor-not-allowed"
            title="Gravação de vídeo — implementação futura"
          >
            <IconVideo />
            Gravar Vídeo
          </button>
        </div>

        {/* Textarea + action buttons */}
        <div className="relative flex items-end gap-2 px-3 py-3 bg-surface-container-low/20">
          {/* File attachment icon button (left) */}
          <button
            onClick={() => fileInputRef.current?.click()}
            className="mb-1 flex-shrink-0 w-9 h-9 rounded-full flex items-center justify-center text-on-surface-variant hover:bg-surface-variant hover:text-primary transition-colors"
            title="Anexar arquivo"
          >
            <IconAttach />
          </button>

          <textarea
            ref={textareaRef}
            value={text}
            onChange={handleTextareaChange}
            onKeyDown={handleKeyDown}
            disabled={isLoading}
            className="flex-1 bg-transparent border-none focus:ring-0 resize-none py-2 min-h-[40px] max-h-[200px] text-on-surface placeholder:text-on-surface-variant/50 text-sm outline-none"
            placeholder="Digite em português ou em Libras (ex: EU IR ESCOLA)..."
            rows={1}
          />

          {/* Send button (right) */}
          <button
            onClick={handleSend}
            disabled={!canSend}
            className={[
              "mb-1 flex-shrink-0 w-9 h-9 rounded-full flex items-center justify-center transition-all",
              canSend
                ? "bg-primary text-on-primary hover:bg-primary/90 shadow-sm"
                : "bg-surface-variant text-on-surface-variant opacity-40 cursor-not-allowed"
            ].join(" ")}
          >
            {isLoading ? <IconSpinner /> : <IconSend />}
          </button>
        </div>
      </div>

      <footer className="w-full max-w-4xl mt-3 text-center pointer-events-auto">
        <p className="text-[11px] text-on-surface-variant/60">
          LibrasSign pode cometer erros. Para situações importantes, consulte um intérprete certificado.
        </p>
      </footer>

      {/* Hidden file inputs */}
      <input ref={fileInputRef} type="file" accept="*/*" onChange={handleFileChange} className="sr-only" aria-hidden />
      <input ref={imageInputRef} type="file" accept="image/*" onChange={handleImageChange} className="sr-only" aria-hidden />
    </div>
  )
}
