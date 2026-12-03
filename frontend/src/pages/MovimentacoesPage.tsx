import { useEffect, useState } from 'react'
import { listarMovimentacoes } from '../api'
import type { Movimentacao, MovimentacaoFiltros, Produto } from '../api'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { Input } from '../components/ui/Input'
import { ProductPicker } from '../components/ProductPicker'
import './MovimentacoesPage.css'

function formatarDataHora(iso: string) {
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) {
    return '—'
  }
  return d.toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export function MovimentacoesPage() {
  const [produto, setProduto] = useState<Produto | null>(null)
  const [dataInicio, setDataInicio] = useState('')
  const [dataFim, setDataFim] = useState('')
  const [tipo, setTipo] = useState('')

  const [movimentacoes, setMovimentacoes] = useState<Movimentacao[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  function montarFiltros(): MovimentacaoFiltros {
    const filtros: MovimentacaoFiltros = {}
    if (produto) filtros.produtoId = produto.id
    if (dataInicio) filtros.dataInicio = dataInicio
    if (dataFim) filtros.dataFim = dataFim
    if (tipo === 'entrada' || tipo === 'saida') filtros.tipo = tipo
    return filtros
  }

  async function buscar(filtros: MovimentacaoFiltros) {
    setLoading(true)
    setError(null)
    try {
      setMovimentacoes(await listarMovimentacoes(filtros))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao carregar movimentações')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    buscar({})
  }, [])

  function aplicarFiltros() {
    buscar(montarFiltros())
  }

  function limparFiltros() {
    setProduto(null)
    setDataInicio('')
    setDataFim('')
    setTipo('')
    buscar({})
  }

  return (
    <div className="page">
      <div className="page__header">
        <div>
          <h1 className="page__title">Movimentações</h1>
          <p className="page__subtitle">Histórico de entradas e saídas</p>
        </div>
      </div>

      <Card className="filtros">
        <ProductPicker value={produto} onChange={setProduto} />
        <Input
          label="De"
          name="dataInicio"
          type="date"
          value={dataInicio}
          onChange={(e) => setDataInicio(e.target.value)}
        />
        <Input
          label="Até"
          name="dataFim"
          type="date"
          value={dataFim}
          onChange={(e) => setDataFim(e.target.value)}
        />
        <div className="field">
          <label className="field__label" htmlFor="tipo">
            Tipo
          </label>
          <select
            id="tipo"
            className="input"
            value={tipo}
            onChange={(e) => setTipo(e.target.value)}
          >
            <option value="">Todos</option>
            <option value="entrada">Entrada</option>
            <option value="saida">Saída</option>
          </select>
        </div>
        <div className="filtros__acoes">
          <Button onClick={aplicarFiltros}>Aplicar</Button>
          <Button variant="ghost" onClick={limparFiltros}>
            Limpar
          </Button>
        </div>
      </Card>

      {error && <p className="page__error">{error}</p>}

      <Card className="table-card">
        {loading ? (
          <p className="page__empty">Carregando...</p>
        ) : movimentacoes.length === 0 ? (
          <p className="page__empty">Nenhuma movimentação encontrada.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th className="table__num">Data/Hora</th>
                <th>Produto</th>
                <th>Lote</th>
                <th>Tipo</th>
                <th className="table__num">Qtd.</th>
                <th>Dispensação</th>
              </tr>
            </thead>
            <tbody>
              {movimentacoes.map((m) => (
                <tr key={m.id}>
                  <td className="table__muted table__num">{formatarDataHora(m.dataHora)}</td>
                  <td className="table__nome">{m.produtoNome}</td>
                  <td className="mono">{m.numeroLote}</td>
                  <td>
                    {m.tipo === 'entrada' ? (
                      <Badge variant="success">Entrada</Badge>
                    ) : (
                      <Badge variant="info">Saída</Badge>
                    )}
                  </td>
                  <td className="table__num">{m.quantidade} un.</td>
                  <td className="table__muted">
                    {m.dispensacaoId ? (
                      <>
                        {m.paciente} · {m.prescritor} ({m.crm})
                      </>
                    ) : (
                      '—'
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </Card>
    </div>
  )
}
