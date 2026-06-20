import { createContext, useContext, useState, useCallback, type ReactNode } from "react"
import { authApi } from "@/api/auth"
import type { User } from "@/types"

interface AuthContextValue {
  user: User | null
  isAuthenticated: boolean
  login: (email: string, password: string) => Promise<void>
  register: (name: string, email: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(() => {
    const stored = localStorage.getItem("user")
    return stored ? JSON.parse(stored) : null
  })

  const persistSession = (authResponse: { user: User; accessToken: string; refreshToken: string }) => {
    localStorage.setItem("accessToken", authResponse.accessToken)
    localStorage.setItem("refreshToken", authResponse.refreshToken)
    localStorage.setItem("user", JSON.stringify(authResponse.user))
    setUser(authResponse.user)
  }

  const login = useCallback(async (email: string, password: string) => {
    // Mock login fallback
    if (email === "teste@librassign.com" && password === "123456") {
      persistSession({
        user: { id: "mock-id", name: "Usuário Teste", email: "teste@librassign.com" },
        accessToken: "mock-access-token",
        refreshToken: "mock-refresh-token"
      })
      return
    }

    const response = await authApi.login(email, password)
    persistSession(response)
  }, [])

  const register = useCallback(async (name: string, email: string, password: string) => {
    const response = await authApi.register(name, email, password)
    persistSession(response)
  }, [])

  const logout = useCallback(() => {
    authApi.logout().catch(() => {}) // best-effort — não bloqueia o logout local
    localStorage.removeItem("accessToken")
    localStorage.removeItem("refreshToken")
    localStorage.removeItem("user")
    setUser(null)
  }, [])

  return (
    <AuthContext.Provider value={{ user, isAuthenticated: !!user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error("useAuth deve ser usado dentro de <AuthProvider>")
  return ctx
}
