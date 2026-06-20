import axios, { AxiosError, type InternalAxiosRequestConfig } from "axios"
import type { ApiErrorResponse } from "@/types"

/**
 * Cliente Axios único, apontando para o API Gateway (porta 8080).
 * NUNCA aponta diretamente para um microsserviço — o Gateway é a
 * única porta de entrada do sistema.
 */
const GATEWAY_URL = import.meta.env.VITE_GATEWAY_URL || "http://localhost:8080"

export const api = axios.create({
  baseURL: GATEWAY_URL,
  headers: { "Content-Type": "application/json" },
})

// ── Interceptor de requisição — injeta o accessToken ────────────
api.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = localStorage.getItem("accessToken")
  if (token && config.headers) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// ── Interceptor de resposta — renova o token em 401 automaticamente ──
let isRefreshing = false
let refreshQueue: Array<(token: string) => void> = []

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiErrorResponse>) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean }

    if (error.response?.status === 401 && !originalRequest._retry) {
      const refreshToken = localStorage.getItem("refreshToken")

      if (!refreshToken) {
        clearSession()
        return Promise.reject(error)
      }

      if (isRefreshing) {
        // Se já existe um refresh em andamento, enfileira esta requisição
        return new Promise((resolve) => {
          refreshQueue.push((newToken: string) => {
            originalRequest.headers.Authorization = `Bearer ${newToken}`
            resolve(api(originalRequest))
          })
        })
      }

      originalRequest._retry = true
      isRefreshing = true

      try {
        const { data } = await axios.post(`${GATEWAY_URL}/auth/refresh`, { refreshToken })
        const newAccessToken = data.accessToken as string

        localStorage.setItem("accessToken", newAccessToken)
        refreshQueue.forEach((cb) => cb(newAccessToken))
        refreshQueue = []

        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`
        return api(originalRequest)
      } catch (refreshError) {
        clearSession()
        return Promise.reject(refreshError)
      } finally {
        isRefreshing = false
      }
    }

    return Promise.reject(error)
  }
)

function clearSession() {
  localStorage.removeItem("accessToken")
  localStorage.removeItem("refreshToken")
  localStorage.removeItem("user")
  window.location.href = "/login"
}

/** Extrai uma mensagem de erro amigável de qualquer erro do Axios */
export function extractErrorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiErrorResponse>(error)) {
    return error.response?.data?.message ?? "Erro de conexão com o servidor."
  }
  return "Erro desconhecido. Tente novamente."
}
