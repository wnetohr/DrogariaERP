import { useState } from 'react'
import type { FormEvent } from 'react'
import { ApiError, registrarEntrada } from '../api'
import type { EntradaPayload, Produto } from '../api'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { Input } from '../components/ui/Input'
import { ProductPicker } from '../components/ProductPicker'
import './EntradasPage.css'

interface FormErrors {
  produto?: string
  numeroLote?: string
  dataValidade?: string
  quantidade?: string
}

export function EntradasPage() {
  const [produto, setProduto] = useState<Produto | null>(null)
  const [numeroLote, setNumeroLote] = useState('')
  const [dataValidade, setDataValidade] = useState('')
  const [quantidade, setQuantidade] = useState('')

  const [errors, setErrors] = useState<FormErrors>({})
  const [submitting, setSubmitting] = useState(false)
  const [sucesso, setSucesso] = useState<string | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  function resetForm() {
    setProduto(null)
    setNumeroLote('')
    setDataValidade('')
    setQuantidade('')
    setErrors({})
  }

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()

    const nextErrors: FormErrors = {}
    if (!produto) {
      nextErrors.produto = 'Selecione um produto'
    }
    if (!numeroLote.trim()) {
      nextErrors.numeroLote = 'Informe o número do lote'
    }
    if (!dataValidade) {
      nextErrors.dataValidade = 'Informe a data de validade'
    }
    const qtd = Number(quantidade)
    if (quantidade.trim() === '' || Number.isNaN(qtd) || qtd <= 0) {
      nextErrors.quantidade = 'Informe uma quantidade maior que zero'
    }

    setErrors(nextErrors)
    if (Object.keys(nextErrors).length > 0) {
      return
    }

    const payload: EntradaPayload = {
      produtoId: produto!.id,
      numeroLote: numeroLote.trim(),
      dataValidade,
      quantidade: qtd,
    }

    setSubmitting(true)
    setErro(null)
    setSucesso(null)
    try {
      const res = await registrarEntrada(payload)
      setSucesso(
        `Entrada registrada: ${res.quantidadeRecebida} un. do lote ${res.numeroLote} (${res.produtoNome}). Estoque atual do lote: ${res.quantidadeAtual} un.`,
      )
      resetForm()
    } catch (err) {
      setErro(err instanceof ApiError ? err.message : 'Erro ao registrar entrada')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="page">
      <div className="page__header">
        <div>
          <h1 className="page__title">Entradas</h1>
          <p className="page__subtitle">Registre a chegada de mercadorias por lote</p>
        </div>
      </div>

      {sucesso && <p className="page__success">{sucesso}</p>}
      {erro && <p className="page__error">{erro}</p>}

      <Card className="entrada-card">
        <form className="form" onSubmit={handleSubmit} noValidate>
          <ProductPicker value={produto} onChange={setProduto} error={errors.produto} />

          <div className="form__row">
            <Input
              label="Número do lote"
              name="numeroLote"
              placeholder="Ex.: LT-2026-001"
              value={numeroLote}
              error={errors.numeroLote}
              onChange={(e) => setNumeroLote(e.target.value)}
            />
            <Input
              label="Data de validade"
              name="dataValidade"
              type="date"
              value={dataValidade}
              error={errors.dataValidade}
              onChange={(e) => setDataValidade(e.target.value)}
            />
          </div>

          <Input
            label="Quantidade"
            name="quantidade"
            type="number"
            min="1"
            placeholder="0"
            value={quantidade}
            error={errors.quantidade}
            onChange={(e) => setQuantidade(e.target.value)}
          />

          <div className="form__actions">
            <Button type="submit" disabled={submitting}>
              {submitting ? 'Registrando...' : 'Registrar entrada'}
            </Button>
          </div>
        </form>
      </Card>
    </div>
  )
}
