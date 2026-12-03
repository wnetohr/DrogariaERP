import { useEffect, useState } from 'react'
import { listarAlertas } from '../api'
import type { Alerta } from '../api'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import './AlertaPage.css'

const PERIODOS = [30, 60, 90]

function formatarData(iso: string) {
  if (!iso) {
    return '—'
  }
  const [ano, mes, dia] = iso.split('-')
  return `${dia}/${mes}/${ano}`
}

function situacao(a: Alerta): { texto: string; variante: 'danger' | 'warning' } {
  if (a.vencido) {
    const dias = -a.diasAteValidade
    const texto = dias === 0 ? 'Vencido hoje' : `Vencido há ${dias} ${dias === 1 ? 'dia' : 'dias'}`
    return { texto, variante: 'danger' }
  }
  if (a.diasAteValidade === 0) {
    return { texto: 'Vence hoje', variante: 'warning' }
  }
  return { texto: `Vence em ${a.diasAteValidade} dias`, variante: 'warning' }
}

export function AlertaPage() {
  const [dias, setDias] = useState(30)
  const [alertas, setAlertas] = useState<Alerta[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let ativo = true
    setLoading(true)
    setError(null)
    listarAlertas(dias)
      .then((a) => {
        if (ativo) setAlertas(a)
      })
      .catch((err) => {
        if (ativo) setError(err instanceof Error ? err.message : 'Erro ao carregar alertas')
      })
      .finally(() => {
        if (ativo) setLoading(false)
      })
    return () => {
      ativo = false
    }
  }, [dias])

  const vencidos = alertas.filter((a) => a.vencido).length

  return (
    <div className="page">
      <div className="page__header">
        <div>
          <h1 className="page__title">Alertas de Validade</h1>
          <p className="page__subtitle">Lotes vencidos e a vencer</p>
        </div>
        <div className="filtro">
          {PERIODOS.map((p) => (
            <Button
              key={p}
              variant={p === dias ? 'primary' : 'secondary'}
              size="sm"
              onClick={() => setDias(p)}
            >
              {p} dias
            </Button>
          ))}
        </div>
      </div>

      {error && <p className="page__error">{error}</p>}
      {!error && !loading && vencidos > 0 && (
        <p className="page__error">Atenção: {vencidos} lote(s) vencido(s)!</p>
      )}

      <Card className="table-card">
        {loading ? (
          <p className="page__empty">Carregando...</p>
        ) : alertas.length === 0 ? (
          <p className="page__empty">Nenhum lote vencido ou a vencer neste período.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Produto</th>
                <th>Lote</th>
                <th className="table__num">Validade</th>
                <th className="table__num">Qtd.</th>
                <th>Situação</th>
              </tr>
            </thead>
            <tbody>
              {alertas.map((a) => {
                const s = situacao(a)
                return (
                  <tr key={a.loteId} className={a.vencido ? 'linha-vencido' : ''}>
                    <td className="table__nome">{a.produtoNome}</td>
                    <td className="mono">{a.numeroLote}</td>
                    <td className="table__num">{formatarData(a.dataValidade)}</td>
                    <td className="table__num">{a.quantidadeAtual} un.</td>
                    <td>
                      <Badge variant={s.variante}>{s.texto}</Badge>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        )}
      </Card>
    </div>
  )
}
