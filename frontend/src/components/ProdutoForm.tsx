import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import type { Produto, ProdutoPayload } from '../api'
import { Button } from './ui/Button'
import { Checkbox } from './ui/Checkbox'
import { Input } from './ui/Input'
import './ProdutoForm.css'

interface ProdutoFormProps {
  initial: Produto | null
  submitting: boolean
  onSubmit: (payload: ProdutoPayload) => void
  onCancel: () => void
}

interface FormState {
  nome: string
  codigoBarras: string
  fabricante: string
  preco: string
  controlado: boolean
  principioAtivo: string
}

const emptyState: FormState = {
  nome: '',
  codigoBarras: '',
  fabricante: '',
  preco: '',
  controlado: false,
  principioAtivo: '',
}

export function ProdutoForm({ initial, submitting, onSubmit, onCancel }: ProdutoFormProps) {
  const [form, setForm] = useState<FormState>(emptyState)
  const [errors, setErrors] = useState<{ nome?: string; preco?: string }>({})

  useEffect(() => {
    if (initial) {
      setForm({
        nome: initial.nome,
        codigoBarras: initial.codigoBarras ?? '',
        fabricante: initial.fabricante ?? '',
        preco: initial.preco != null ? String(initial.preco) : '',
        controlado: initial.controlado,
        principioAtivo: initial.principioAtivo ?? '',
      })
    } else {
      setForm(emptyState)
    }
    setErrors({})
  }, [initial])

  function update<K extends keyof FormState>(key: K, value: FormState[K]) {
    setForm((prev) => ({ ...prev, [key]: value }))
  }

  function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()

    const nextErrors: { nome?: string; preco?: string } = {}
    if (!form.nome.trim()) {
      nextErrors.nome = 'Informe o nome'
    }

    const preco = Number(form.preco)
    if (form.preco.trim() === '' || Number.isNaN(preco)) {
      nextErrors.preco = 'Informe o preço'
    } else if (preco < 0) {
      nextErrors.preco = 'O preço não pode ser negativo'
    }

    setErrors(nextErrors)
    if (Object.keys(nextErrors).length > 0) {
      return
    }

    onSubmit({
      nome: form.nome.trim(),
      codigoBarras: form.codigoBarras.trim() || null,
      fabricante: form.fabricante.trim() || null,
      preco,
      controlado: form.controlado,
      principioAtivo: form.principioAtivo.trim() || null,
    })
  }

  return (
    <form className="form" onSubmit={handleSubmit} noValidate>
      <Input
        label="Nome"
        name="nome"
        placeholder="Ex.: Dipirona 500mg"
        value={form.nome}
        error={errors.nome}
        onChange={(e) => update('nome', e.target.value)}
      />

      <div className="form__row">
        <Input
          label="Código de barras"
          name="codigoBarras"
          placeholder="789..."
          value={form.codigoBarras}
          onChange={(e) => update('codigoBarras', e.target.value)}
        />
        <Input
          label="Fabricante"
          name="fabricante"
          placeholder="Ex.: Medley"
          value={form.fabricante}
          onChange={(e) => update('fabricante', e.target.value)}
        />
      </div>

      <Input
        label="Preço de venda (R$)"
        name="preco"
        type="number"
        step="0.01"
        min="0"
        placeholder="0.00"
        value={form.preco}
        error={errors.preco}
        onChange={(e) => update('preco', e.target.value)}
      />

      <Input
        label="Princípio ativo"
        name="principioAtivo"
        placeholder="Ex.: dipirona sódica"
        value={form.principioAtivo}
        onChange={(e) => update('principioAtivo', e.target.value)}
      />

      <Checkbox
        label="Medicamento controlado"
        name="controlado"
        checked={form.controlado}
        onChange={(e) => update('controlado', e.target.checked)}
      />

      <div className="form__actions">
        <Button variant="ghost" onClick={onCancel} disabled={submitting}>
          Cancelar
        </Button>
        <Button type="submit" disabled={submitting}>
          {submitting ? 'Salvando...' : 'Salvar'}
        </Button>
      </div>
    </form>
  )
}
