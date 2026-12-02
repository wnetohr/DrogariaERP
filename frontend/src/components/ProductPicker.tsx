import { useEffect, useState } from 'react'
import { listarProdutos } from '../api'
import type { Produto } from '../api'
import { Badge } from './ui/Badge'
import { Button } from './ui/Button'
import { Input } from './ui/Input'
import './ProductPicker.css'

interface ProductPickerProps {
  value: Produto | null
  onChange: (produto: Produto | null) => void
  error?: string
}

export function ProductPicker({ value, onChange, error }: ProductPickerProps) {
  const [termo, setTermo] = useState('')
  const [resultados, setResultados] = useState<Produto[]>([])
  const [buscando, setBuscando] = useState(false)

  useEffect(() => {
    setTermo(value ? value.nome : '')
  }, [value])

  useEffect(() => {
    if (!termo.trim() || value) {
      setResultados([])
      return
    }
    const timer = setTimeout(async () => {
      setBuscando(true)
      try {
        setResultados(await listarProdutos(termo))
      } catch {
        setResultados([])
      } finally {
        setBuscando(false)
      }
    }, 300)
    return () => clearTimeout(timer)
  }, [termo, value])

  function selecionar(p: Produto) {
    onChange(p)
    setResultados([])
  }

  function trocar() {
    onChange(null)
    setTermo('')
    setResultados([])
  }

  if (value) {
    return (
      <div className="picker__selected">
        <div>
          <div className="picker__nome">{value.nome}</div>
          <div className="picker__meta">
            {value.codigoBarras ?? 'sem código'} · {value.controlado ? 'Controlado' : 'Livre'}
          </div>
        </div>
        <Button variant="ghost" size="sm" onClick={trocar}>
          Trocar
        </Button>
      </div>
    )
  }

  return (
    <div className="picker">
      <Input
        label="Produto"
        name="produto"
        placeholder="Busque por nome ou código de barras"
        value={termo}
        error={error}
        onChange={(e) => setTermo(e.target.value)}
        autoComplete="off"
      />
      {termo.trim() && (
        <div className="picker__dropdown">
          {buscando && <div className="picker__item picker__empty">Buscando...</div>}
          {!buscando && resultados.length === 0 && (
            <div className="picker__item picker__empty">Nenhum produto encontrado</div>
          )}
          {!buscando &&
            resultados.map((p) => (
              <button
                key={p.id}
                type="button"
                className="picker__item"
                onClick={() => selecionar(p)}
              >
                <span className="picker__item-nome">{p.nome}</span>
                <span className="picker__item-meta">
                  {p.codigoBarras ?? '—'}
                  {p.controlado && <Badge variant="danger">Controlado</Badge>}
                </span>
              </button>
            ))}
        </div>
      )}
    </div>
  )
}
