import { useCallback, useEffect, useState } from 'react'
import {
  ApiError,
  atualizarProduto,
  criarProduto,
  excluirProduto,
  listarProdutos,
} from '../api'
import type { Produto, ProdutoPayload } from '../api'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { Input } from '../components/ui/Input'
import { Modal } from '../components/ui/Modal'
import { ProdutoForm } from '../components/ProdutoForm'
import './ProdutosPage.css'

export function ProdutosPage() {
  const [produtos, setProdutos] = useState<Produto[]>([])
  const [busca, setBusca] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [modalOpen, setModalOpen] = useState(false)
  const [editando, setEditando] = useState<Produto | null>(null)
  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState<string | null>(null)

  const carregar = useCallback(async (termo?: string) => {
    setLoading(true)
    setError(null)
    try {
      setProdutos(await listarProdutos(termo))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao carregar produtos')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    const timer = setTimeout(() => carregar(busca), 300)
    return () => clearTimeout(timer)
  }, [busca, carregar])

  function abrirNovo() {
    setEditando(null)
    setSubmitError(null)
    setModalOpen(true)
  }

  function abrirEdicao(produto: Produto) {
    setEditando(produto)
    setSubmitError(null)
    setModalOpen(true)
  }

  async function handleSubmit(payload: ProdutoPayload) {
    setSubmitting(true)
    setSubmitError(null)
    try {
      if (editando) {
        await atualizarProduto(editando.id, payload)
      } else {
        await criarProduto(payload)
      }
      setModalOpen(false)
      await carregar(busca)
    } catch (err) {
      setSubmitError(err instanceof ApiError ? err.message : 'Erro ao salvar produto')
    } finally {
      setSubmitting(false)
    }
  }

  async function handleExcluir(produto: Produto) {
    if (!window.confirm(`Excluir "${produto.nome}"?`)) {
      return
    }
    try {
      await excluirProduto(produto.id)
      await carregar(busca)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Erro ao excluir produto')
    }
  }

  return (
    <div className="page">
      <div className="page__header">
        <div>
          <h1 className="page__title">Produtos</h1>
          <p className="page__subtitle">Cadastro e consulta de medicamentos</p>
        </div>
        <Button onClick={abrirNovo}>Novo produto</Button>
      </div>

      <div className="page__toolbar">
        <Input
          label="Buscar"
          name="busca"
          placeholder="Buscar por nome ou código de barras"
          value={busca}
          onChange={(e) => setBusca(e.target.value)}
        />
      </div>

      {error && <p className="page__error">{error}</p>}

      <Card className="table-card">
        {loading ? (
          <p className="page__empty">Carregando...</p>
        ) : produtos.length === 0 ? (
          <p className="page__empty">Nenhum produto encontrado.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Nome</th>
                <th>Código de barras</th>
                <th>Fabricante</th>
                <th className="table__num">Preço</th>
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {produtos.map((p) => (
                <tr key={p.id}>
                  <td className="table__nome">
                    <div>{p.nome}</div>
                    {p.principioAtivo && (
                      <div className="table__sub">{p.principioAtivo}</div>
                    )}
                  </td>
                  <td className="table__muted mono">{p.codigoBarras ?? '—'}</td>
                  <td>{p.fabricante ?? '—'}</td>
                  <td className="table__num">R$ {Number(p.preco).toFixed(2)}</td>
                  <td>
                    {p.controlado ? (
                      <Badge variant="danger">Controlado</Badge>
                    ) : (
                      <Badge variant="neutral">Livre</Badge>
                    )}
                  </td>
                  <td className="table__actions">
                    <Button variant="ghost" size="sm" onClick={() => abrirEdicao(p)}>
                      Editar
                    </Button>
                    <Button variant="danger" size="sm" onClick={() => handleExcluir(p)}>
                      Excluir
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </Card>

      <Modal
        open={modalOpen}
        title={editando ? 'Editar produto' : 'Novo produto'}
        onClose={() => setModalOpen(false)}
      >
        {submitError && <p className="page__error">{submitError}</p>}
        <ProdutoForm
          initial={editando}
          submitting={submitting}
          onSubmit={handleSubmit}
          onCancel={() => setModalOpen(false)}
        />
      </Modal>
    </div>
  )
}
