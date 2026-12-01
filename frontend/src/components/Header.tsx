import './Header.css'

export function Header() {
  return (
    <header className="header">
      <div className="header__inner">
        <span className="header__brand">Drogaria ERP</span>
        <nav className="header__nav">
          <span className="header__link header__link--active">Produtos</span>
        </nav>
      </div>
    </header>
  )
}
