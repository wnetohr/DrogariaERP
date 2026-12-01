import { Header } from './components/Header'
import { ProdutosPage } from './pages/ProdutosPage'
import './App.css'

function App() {
  return (
    <div className="app-shell">
      <Header />
      <main className="app-main">
        <ProdutosPage />
      </main>
    </div>
  )
}

export default App
