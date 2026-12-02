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
  let res: Response
  try {
    res = await fetch(`${API_URL}${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    })
  } catch {
    throw new ApiError(0, 'Não foi possível conectar ao servidor. Verifique se a API está em execução.')
  }

  if (!res.ok) {
    let message =
      res.status >= 500
        ? 'Erro no servidor. Tente novamente em instantes.'
        : `Erro ${res.status}`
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

export interface EntradaPayload {
  produtoId: number
  numeroLote: string
  dataValidade: string
  quantidade: number
}

export interface EntradaResponse {
  loteId: number
  produtoId: number
  produtoNome: string
  numeroLote: string
  dataValidade: string
  quantidadeAtual: number
  quantidadeRecebida: number
  movimentacaoId: number
}

export function registrarEntrada(payload: EntradaPayload) {
  return request<EntradaResponse>('/entradas', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export interface Lote {
  id: number
  produtoId: number
  numeroLote: string
  dataValidade: string
  quantidadeAtual: number
}

export function listarLotes(produtoId: number) {
  return request<Lote[]>(`/lotes?produtoId=${produtoId}`)
}

export interface SaidaPayload {
  produtoId: number
  quantidade: number
  paciente?: string | null
  prescritor?: string | null
  crm?: string | null
}

export interface SaidaLoteBaixa {
  loteId: number
  numeroLote: string
  dataValidade: string
  quantidadeBaixada: number
  quantidadeRestante: number
}

export interface SaidaResponse {
  produtoId: number
  produtoNome: string
  controlado: boolean
  quantidade: number
  baixas: SaidaLoteBaixa[]
  dispensacaoId: number | null
}

export function registrarSaida(payload: SaidaPayload) {
  return request<SaidaResponse>('/saidas', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export interface EstoqueItem {
  produtoId: number
  nome: string
  codigoBarras: string | null
  controlado: boolean
  quantidadeTotal: number
}

export function listarEstoque() {
  return request<EstoqueItem[]>('/estoque')
}

export interface Alerta {
  loteId: number
  produtoId: number
  produtoNome: string
  numeroLote: string
  dataValidade: string
  quantidadeAtual: number
  vencido: boolean
  diasAteValidade: number
}

export function listarAlertas(dias: number) {
  return request<Alerta[]>(`/alertas?dias=${dias}`)
}

export interface Movimentacao {
  id: number
  tipo: 'entrada' | 'saida'
  quantidade: number
  dataHora: string
  usuario: string | null
  produtoId: number
  produtoNome: string
  numeroLote: string
  dispensacaoId: number | null
  paciente: string | null
  prescritor: string | null
  crm: string | null
}

export interface MovimentacaoFiltros {
  produtoId?: number
  dataInicio?: string
  dataFim?: string
  tipo?: 'entrada' | 'saida'
}

export function listarMovimentacoes(filtros?: MovimentacaoFiltros) {
  const params = new URLSearchParams()
  if (filtros?.produtoId) params.set('produtoId', String(filtros.produtoId))
  if (filtros?.dataInicio) params.set('dataInicio', filtros.dataInicio)
  if (filtros?.dataFim) params.set('dataFim', filtros.dataFim)
  if (filtros?.tipo) params.set('tipo', filtros.tipo)
  const qs = params.toString()
  return request<Movimentacao[]>(`/movimentacoes${qs ? `?${qs}` : ''}`)
}
