import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { ApiError, listarLotes, registrarSaida } from '../api'
import type { Lote, Produto, SaidaResponse } from '../api'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { Input } from '../components/ui/Input'
import { ProductPicker } from '../components/ProductPicker'
import './SaidasPage.css'

interface FormErrors {
  produto?: string
  quantidade?: string
  paciente?: string
  prescritor?: string
  crm?: string
}

function formatarData(iso: string) {
  if (!iso) {
    return '—'
  }
  const [ano, mes, dia] = iso.split('-')
  return `${dia}/${mes}/${ano}`
}

function hojeIso() {
  const d = new Date()
  const mes = String(d.getMonth() + 1).padStart(2, '0')
  const dia = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${mes}-${dia}`
}

export function SaidasPage() {
  const [produto, setProduto] = useState<Produto | null>(null)
  const [lotes, setLotes] = useState<Lote[]>([])
  const [carregandoLotes, setCarregandoLotes] = useState(false)

  const [quantidade, setQuantidade] = useState('')
  const [paciente, setPaciente] = useState('')
  const [prescritor, setPrescritor] = useState('')
  const [crm, setCrm] = useState('')

  const [errors, setErrors] = useState<FormErrors>({})
  const [submitting, setSubmitting] = useState(false)
  const [resultado, setResultado] = useState<SaidaResponse | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    if (!produto) {
      setLotes([])
      setResultado(null)
      return
    }
    let ativo = true
    setCarregandoLotes(true)
    setResultado(null)
    listarLotes(produto.id)
      .then((ls) => {
        if (ativo) setLotes(ls)
      })
      .catch((err) => {
        if (ativo) {
          setLotes([])
          setErro(err instanceof ApiError ? err.message : 'Erro ao carregar lotes')
        }
      })
      .finally(() => {
        if (ativo) setCarregandoLotes(false)
      })
    return () => {
      ativo = false
    }
  }, [produto])

  // Mesma regra do backend: lote com validade anterior a hoje está vencido e não pode ser dispensado.
  const hoje = hojeIso()
  const comSaldo = lotes.filter((l) => l.quantidadeAtual > 0)
  const disponiveis = comSaldo.filter((l) => l.dataValidade >= hoje)
  const quantidadeVencida = comSaldo
    .filter((l) => l.dataValidade < hoje)
    .reduce((soma, l) => soma + l.quantidadeAtual, 0)

  function trocarProduto(p: Produto | null) {
    setProduto(p)
    setQuantidade('')
    setPaciente('')
    setPrescritor('')
    setCrm('')
    setErrors({})
    setErro(null)
  }

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()

    const nextErrors: FormErrors = {}
    if (!produto) {
      nextErrors.produto = 'Selecione um produto'
    }
    const qtd = Number(quantidade)
    if (quantidade.trim() === '' || Number.isNaN(qtd) || qtd <= 0) {
      nextErrors.quantidade = 'Informe uma quantidade maior que zero'
    }
    if (produto?.controlado) {
      if (!paciente.trim()) nextErrors.paciente = 'Informe o nome do paciente'
      if (!prescritor.trim()) nextErrors.prescritor = 'Informe o nome do prescritor'
      if (!crm.trim()) nextErrors.crm = 'Informe o CRM do prescritor'
    }

    setErrors(nextErrors)
    if (Object.keys(nextErrors).length > 0) {
      return
    }

    setSubmitting(true)
    setErro(null)
    setResultado(null)
    try {
      const res = await registrarSaida({
        produtoId: produto!.id,
        quantidade: qtd,
        paciente: paciente.trim() || null,
        prescritor: prescritor.trim() || null,
        crm: crm.trim() || null,
      })
      setResultado(res)
      setQuantidade('')
      setPaciente('')
      setPrescritor('')
      setCrm('')
      setLotes(await listarLotes(produto!.id))
    } catch (err) {
      setErro(err instanceof ApiError ? err.message : 'Erro ao registrar saída')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="page">
      <div className="page__header">
        <div>
          <h1 className="page__title">Saídas</h1>
          <p className="page__subtitle">Venda ou dispensação com baixa por validade (FEFO)</p>
        </div>
      </div>

      {erro && <p className="page__error">{erro}</p>}

      <Card className="saida-card">
        <form className="form" onSubmit={handleSubmit} noValidate>
          <ProductPicker value={produto} onChange={trocarProduto} error={errors.produto} />

          {produto && (
            <div className="lotes">
              <h3 className="lotes__title">Lotes disponíveis (FEFO)</h3>
              {carregandoLotes ? (
                <p className="lotes__empty">Carregando lotes...</p>
              ) : disponiveis.length === 0 ? (
                <p className="lotes__empty">Sem estoque disponível para este produto.</p>
              ) : (
                <ul className="lotes__list">
                  {disponiveis.map((l, i) => (
                    <li key={l.id} className={`lote-item ${i === 0 ? 'lote-item--sugerido' : ''}`}>
                      <div className="lote-item__info">
                        <span className="lote-item__numero mono">{l.numeroLote}</span>
                        <span className="lote-item__meta">
                          Validade {formatarData(l.dataValidade)}
                        </span>
                      </div>
                      {i === 0 && <Badge variant="info">Sugerido (FEFO)</Badge>}
                      <span className="lote-item__qtd">{l.quantidadeAtual} un.</span>
                    </li>
                  ))}
                </ul>
              )}
              {!carregandoLotes && quantidadeVencida > 0 && (
                <p className="lotes__empty">
                  {quantidadeVencida} un. em lotes vencidos não podem ser dispensadas.
                </p>
              )}
            </div>
          )}

          <Input
            label="Quantidade a dar baixa"
            name="quantidade"
            type="number"
            min="1"
            placeholder="0"
            value={quantidade}
            error={errors.quantidade}
            onChange={(e) => setQuantidade(e.target.value)}
          />

          {produto?.controlado && (
            <div className="controlado">
              <p className="controlado__titulo">Medicamento controlado — dados obrigatórios</p>
              <Input
                label="Paciente"
                name="paciente"
                placeholder="Nome do paciente"
                value={paciente}
                error={errors.paciente}
                onChange={(e) => setPaciente(e.target.value)}
              />
              <div className="form__row">
                <Input
                  label="Prescritor"
                  name="prescritor"
                  placeholder="Nome do prescritor"
                  value={prescritor}
                  error={errors.prescritor}
                  onChange={(e) => setPrescritor(e.target.value)}
                />
                <Input
                  label="CRM"
                  name="crm"
                  placeholder="CRM do prescritor"
                  value={crm}
                  error={errors.crm}
                  onChange={(e) => setCrm(e.target.value)}
                />
              </div>
            </div>
          )}

          <div className="form__actions">
            <Button type="submit" disabled={submitting}>
              {submitting ? 'Registrando...' : 'Registrar saída'}
            </Button>
          </div>
        </form>
      </Card>

      {resultado && (
        <Card className="resultado">
          <h3 className="resultado__titulo">Saída registrada</h3>
          <p className="resultado__resumo">
            {resultado.quantidade} un. de {resultado.produtoNome}
            {resultado.controlado && ' (dispensação controlada)'}
          </p>
          <ul className="resultado__lista">
            {resultado.baixas.map((b) => (
              <li key={b.loteId} className="resultado__item">
                Lote {b.numeroLote} · validade {formatarData(b.dataValidade)}:{' '}
                <strong>-{b.quantidadeBaixada} un.</strong> (restante {b.quantidadeRestante})
              </li>
            ))}
          </ul>
        </Card>
      )}
    </div>
  )
}
