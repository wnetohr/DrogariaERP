import { useCallback, useEffect, useState } from 'react'
import { listarEstoque, listarLotes } from '../api'
import type { EstoqueItem, Lote } from '../api'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { Modal } from '../components/ui/Modal'
import './EstoquePage.css'

function formatarData(iso: string) {
  if (!iso) {
    return '—'
  }
  const [ano, mes, dia] = iso.split('-')
  return `${dia}/${mes}/${ano}`
}

export function EstoquePage() {
  const [itens, setItens] = useState<EstoqueItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [detalhe, setDetalhe] = useState<EstoqueItem | null>(null)
  const [lotes, setLotes] = useState<Lote[]>([])
  const [carregandoLotes, setCarregandoLotes] = useState(false)

  const carregar = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      setItens(await listarEstoque())
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao carregar estoque')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  async function abrirDetalhe(item: EstoqueItem) {
    setDetalhe(item)
    setCarregandoLotes(true)
    setLotes([])
    try {
      setLotes(await listarLotes(item.produtoId))
    } catch {
      setLotes([])
    } finally {
      setCarregandoLotes(false)
    }
  }

  return (
    <div className="page">
      <div className="page__header">
        <div>
          <h1 className="page__title">Estoque</h1>
          <p className="page__subtitle">Quantidade total disponível por produto</p>
        </div>
        <Button variant="secondary" onClick={carregar}>
          Atualizar
        </Button>
      </div>

      {error && <p className="page__error">{error}</p>}

      <Card className="table-card">
        {loading ? (
          <p className="page__empty">Carregando...</p>
        ) : itens.length === 0 ? (
          <p className="page__empty">Nenhum produto cadastrado.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Produto</th>
                <th>Código de barras</th>
                <th>Status</th>
                <th className="table__num">Qtd. total</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {itens.map((item) => (
                <tr key={item.produtoId}>
                  <td className="table__nome">{item.nome}</td>
                  <td className="table__muted mono">{item.codigoBarras ?? '—'}</td>
                  <td>
                    {item.controlado ? (
                      <Badge variant="danger">Controlado</Badge>
                    ) : (
                      <Badge variant="neutral">Livre</Badge>
                    )}
                  </td>
                  <td className={`table__num ${item.quantidadeTotal === 0 ? 'table__muted' : ''}`}>
                    {item.quantidadeTotal} un.
                  </td>
                  <td className="table__actions">
                    <Button variant="ghost" size="sm" onClick={() => abrirDetalhe(item)}>
                      Ver lotes
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </Card>

      <Modal
        open={!!detalhe}
        title={detalhe ? `Lotes — ${detalhe.nome}` : ''}
        onClose={() => setDetalhe(null)}
      >
        {carregandoLotes ? (
          <p className="page__empty">Carregando lotes...</p>
        ) : lotes.length === 0 ? (
          <p className="page__empty">Sem lotes registrados.</p>
        ) : (
          <ul className="lote-detalhe">
            {lotes.map((l) => (
              <li key={l.id} className="lote-detalhe__item">
                <div className="lote-detalhe__info">
                  <span className="lote-detalhe__numero mono">{l.numeroLote}</span>
                  <span className="lote-detalhe__meta">
                    Validade {formatarData(l.dataValidade)}
                  </span>
                </div>
                <span className="lote-detalhe__qtd">{l.quantidadeAtual} un.</span>
              </li>
            ))}
          </ul>
        )}
      </Modal>
    </div>
  )
}
