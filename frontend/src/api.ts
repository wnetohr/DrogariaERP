export const API_URL = import.meta.env.VITE_API_URL ?? '/api'

export interface HealthResponse {
  status: string
  database: string
  timestamp: string
}

export interface Produto {
  id: number
  nome: string
  codigoBarras: string | null
  fabricante: string | null
  preco: number
  controlado: boolean
  principioAtivo: string | null
}

export interface ProdutoPayload {
  nome: string
  codigoBarras?: string | null
  fabricante?: string | null
  preco: number
  controlado: boolean
  principioAtivo?: string | null
}

export class ApiError extends Error {
  status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${API_URL}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })

  if (!res.ok) {
    let message = `Erro ${res.status}`
    try {
      const body = await res.json()
      if (body?.erro) message = body.erro
      else if (body?.message) message = body.message
    } catch {
      // corpo não é JSON
    }
    throw new ApiError(res.status, message)
  }

  if (res.status === 204) {
    return undefined as T
  }

  return res.json()
}

export function getHealth() {
  return request<HealthResponse>('/health')
}

export function listarProdutos(busca?: string) {
  const query = busca ? `?busca=${encodeURIComponent(busca)}` : ''
  return request<Produto[]>(`/produtos${query}`)
}

export function criarProduto(payload: ProdutoPayload) {
  return request<Produto>('/produtos', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function atualizarProduto(id: number, payload: ProdutoPayload) {
  return request<Produto>(`/produtos/${id}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  })
}

export function excluirProduto(id: number) {
  return request<void>(`/produtos/${id}`, { method: 'DELETE' })
}
