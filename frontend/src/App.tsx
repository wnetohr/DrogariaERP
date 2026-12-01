import { useEffect, useState } from 'react'
import { getHealth } from './api'
import type { HealthResponse } from './api'
import './App.css'

function App() {
  const [health, setHealth] = useState<HealthResponse | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    getHealth()
      .then(setHealth)
      .catch((err: Error) => setError(err.message))
  }, [])

  return (
    <main className="app">
      <h1>Drogaria ERP</h1>
      <p className="subtitle">Controle de estoque de drogarias</p>

      <section className="status-card">
        {error && <p className="status error">Falha ao conectar na API: {error}</p>}
        {!health && !error && <p className="status loading">Conectando na API...</p>}
        {health && (
          <p className={`status ${health.status === 'ok' ? 'ok' : 'warn'}`}>
            API: {health.status} — Banco: {health.database}
          </p>
        )}
      </section>
    </main>
  )
}

export default App
