import React, { useState } from 'react';
import { Link, NavLink } from 'react-router-dom';
import { FlaskConical, LogIn, Menu, Search, UserPlus, X, LayoutDashboard } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

export function PublicLayout({ children }: { children: React.ReactNode }) {
  const [menuOpen, setMenuOpen] = useState(false);
  const { usuario, tieneRol } = useAuth();

  const panelDestino = tieneRol('ORGANIZADOR', 'ADMINISTRADOR')
    ? '/organizador/resumen'
    : '/evaluador/perfil';

  return (
    <div className="public-wrapper">
      <header className="public-header">
        <div className="public-header-inner">
          <Link to="/" className="brand-link" onClick={() => setMenuOpen(false)}>
            <span className="brand-badge" aria-hidden="true">
              <FlaskConical size={20} />
            </span>
            <span>
              <span style={{ display: 'block', lineHeight: 1.2 }}>Eventos Científicos</span>
              <span style={{ display: 'block', fontSize: '0.75rem', color: '#cbd5e1', fontWeight: 400 }}>
                Módulo 2 · Evaluadores
              </span>
            </span>
          </Link>

          <button
            type="button"
            className="mobile-menu-btn"
            aria-label={menuOpen ? 'Cerrar menú' : 'Abrir menú'}
            aria-expanded={menuOpen}
            onClick={() => setMenuOpen((prev) => !prev)}
          >
            {menuOpen ? <X size={20} /> : <Menu size={20} />}
          </button>

          <nav className={`public-nav ${menuOpen ? 'is-open' : ''}`} aria-label="Navegación principal">
            <NavLink
              to="/"
              end
              className={({ isActive }) => `public-nav-link ${isActive ? 'is-active' : ''}`}
              onClick={() => setMenuOpen(false)}
            >
              Convocatoria
            </NavLink>
            <NavLink
              to="/registro-evaluador"
              className={({ isActive }) => `public-nav-link ${isActive ? 'is-active' : ''}`}
              onClick={() => setMenuOpen(false)}
            >
              <UserPlus size={16} aria-hidden="true" />
              Registrarse como evaluador
            </NavLink>
            <NavLink
              to="/estado-solicitud"
              className={({ isActive }) => `public-nav-link ${isActive ? 'is-active' : ''}`}
              onClick={() => setMenuOpen(false)}
            >
              <Search size={16} aria-hidden="true" />
              Estado de solicitud
            </NavLink>

            {usuario ? (
              <Link
                to={panelDestino}
                className="btn btn-primary btn-sm"
                onClick={() => setMenuOpen(false)}
              >
                <LayoutDashboard size={16} aria-hidden="true" />
                Ir a mi panel
              </Link>
            ) : (
              <NavLink
                to="/login"
                className={({ isActive }) => `public-nav-link ${isActive ? 'is-active' : ''}`}
                onClick={() => setMenuOpen(false)}
              >
                <LogIn size={16} aria-hidden="true" />
                Iniciar sesión
              </NavLink>
            )}
          </nav>
        </div>
      </header>

      <main className="public-main">{children}</main>

      <footer className="public-footer">
        <div className="public-footer-inner">
          <div>
            <strong>Plataforma Segura para la Gestión de Eventos de Divulgación Científica</strong>
            <div>Módulo 2: Registro y confirmación de evaluadores · Equipo 2 (Neftalí)</div>
          </div>
          <div>
            <span>Manual de Diseño v1.0 · Accesibilidad WCAG 2.2 AA · Protección de datos</span>
          </div>
        </div>
      </footer>
    </div>
  );
}
