export const API_URL = import.meta.env.VITE_API_URL ?? '/api'

export interface HealthResponse {
  status: string
  database: string
  timestamp: string
}

export async function getHealth(): Promise<HealthResponse> {
  const res = await fetch(`${API_URL}/health`)
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}`)
  }
  return res.json()
}
