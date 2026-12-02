import { useState } from 'react'
import { Header } from './components/Header'
import type { PageKey } from './components/Header'
import { EntradasPage } from './pages/EntradasPage'
import { EstoquePage } from './pages/EstoquePage'
import { ProdutosPage } from './pages/ProdutosPage'
import { SaidasPage } from './pages/SaidasPage'
import './styles/layout.css'
import './App.css'

function App() {
  const [page, setPage] = useState<PageKey>('produtos')

  return (
    <div className="app-shell">
      <Header active={page} onNavigate={setPage} />
      <main className="app-main">
        {page === 'produtos' && <ProdutosPage />}
        {page === 'entradas' && <EntradasPage />}
        {page === 'saidas' && <SaidasPage />}
        {page === 'estoque' && <EstoquePage />}
      </main>
    </div>
  )
}

export default App
