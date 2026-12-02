import './Header.css'

export type PageKey = 'produtos' | 'entradas' | 'saidas' | 'estoque' | 'alertas' | 'movimentacoes'

const NAV_ITEMS: { key: PageKey; label: string }[] = [
  { key: 'produtos', label: 'Produtos' },
  { key: 'entradas', label: 'Entradas' },
  { key: 'saidas', label: 'Saídas' },
  { key: 'estoque', label: 'Estoque' },
  { key: 'alertas', label: 'Alertas' },
  { key: 'movimentacoes', label: 'Movimentações' },
]

interface HeaderProps {
  active: PageKey
  onNavigate: (page: PageKey) => void
}

export function Header({ active, onNavigate }: HeaderProps) {
  return (
    <header className="header">
      <div className="header__inner">
        <span className="header__brand">Drogaria ERP</span>
        <nav className="header__nav">
          {NAV_ITEMS.map((item) => (
            <button
              key={item.key}
              type="button"
              className={`header__link ${item.key === active ? 'header__link--active' : ''}`}
              onClick={() => onNavigate(item.key)}
            >
              {item.label}
            </button>
          ))}
        </nav>
      </div>
    </header>
  )
}
