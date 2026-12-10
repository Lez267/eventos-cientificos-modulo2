import React, { useState } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import {
  BarChart3,
  Bell,
  CalendarClock,
  ClipboardCheck,
  FileSearch,
  Home,
  LogOut,
  Menu,
  ShieldCheck,
  UserCheck,
  Users,
  X,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { Alert } from '../feedback/Alert';

interface AppShellProps {
  area: 'organizador' | 'evaluador';
  children: React.ReactNode;
}

export function AppShell({ area, children }: AppShellProps) {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const { usuario, logout, avisoInactividad, descartarAvisoInactividad } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const navItems =
    area === 'organizador'
      ? [
          { to: '/organizador/resumen', label: 'Resumen', icon: <BarChart3 size={18} aria-hidden="true" /> },
          { to: '/organizador/solicitudes', label: 'Solicitudes', icon: <ClipboardCheck size={18} aria-hidden="true" /> },
          { to: '/organizador/evaluadores', label: 'Evaluadores', icon: <Users size={18} aria-hidden="true" /> },
          { to: '/organizador/auditoria', label: 'Auditoría', icon: <FileSearch size={18} aria-hidden="true" /> },
        ]
      : [
          { to: '/evaluador/perfil', label: 'Mi perfil', icon: <UserCheck size={18} aria-hidden="true" /> },
          { to: '/evaluador/preferencias', label: 'Preferencias y disponibilidad', icon: <CalendarClock size={18} aria-hidden="true" /> },
          { to: '/evaluador/notificaciones', label: 'Notificaciones', icon: <Bell size={18} aria-hidden="true" /> },
        ];

  return (
    <div className="app-shell">
      <div
        className={`sidebar-overlay ${sidebarOpen ? 'is-open' : ''}`}
        onClick={() => setSidebarOpen(false)}
        aria-hidden="true"
      />

      <aside className={`sidebar ${sidebarOpen ? 'is-open' : ''}`} aria-label="Navegación interna">
        <div className="sidebar-brand">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div>
              <div className="sidebar-brand-title">EVENTO</div>
              <div className="sidebar-brand-sub">
                {area === 'organizador' ? 'Panel del organizador' : 'Área del evaluador'}
              </div>
            </div>
            <button
              type="button"
              className="mobile-menu-btn"
              aria-label="Cerrar menú lateral"
              onClick={() => setSidebarOpen(false)}
            >
              <X size={18} />
            </button>
          </div>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `sidebar-link ${isActive ? 'is-active' : ''}`}
              onClick={() => setSidebarOpen(false)}
            >
              {item.icon}
              <span>{item.label}</span>
            </NavLink>
          ))}

          <div style={{ marginTop: 'auto', paddingTop: 16 }}>
            <NavLink
              to="/"
              className="sidebar-link"
              onClick={() => setSidebarOpen(false)}
            >
              <Home size={18} aria-hidden="true" />
              <span>Sitio público</span>
            </NavLink>
          </div>
        </nav>

        <div className="sidebar-footer">
          <div style={{ fontSize: '0.8rem', color: '#cbd5e1', marginBottom: 8, display: 'flex', alignItems: 'center', gap: 6 }}>
            <ShieldCheck size={15} aria-hidden="true" />
            <span>Sesión protegida (30 min)</span>
          </div>
          <button
            type="button"
            className="btn btn-secondary btn-sm btn-block"
            onClick={handleLogout}
          >
            <LogOut size={16} aria-hidden="true" />
            Cerrar sesión
          </button>
        </div>
      </aside>

      <div className="app-body">
        <header className="topbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <button
              type="button"
              className="mobile-menu-btn"
              style={{ color: 'var(--color-navy)', borderColor: 'var(--color-border)' }}
              aria-label="Abrir menú lateral"
              onClick={() => setSidebarOpen(true)}
            >
              <Menu size={20} />
            </button>
            <div>
              <div style={{ fontWeight: 600, color: 'var(--color-navy)', fontSize: '0.95rem' }}>
                Plataforma de Eventos Científicos
              </div>
              <div className="text-muted">Módulo 2 · Registro y confirmación de evaluadores</div>
            </div>
          </div>

          <div className="topbar-user">
            <div style={{ textAlign: 'right' }}>
              <div style={{ fontWeight: 600, fontSize: '0.9rem', color: 'var(--color-navy)' }}>
                {usuario?.nombreCompleto}
              </div>
              <div className="text-muted">{usuario?.roles.join(' · ')}</div>
            </div>
          </div>
        </header>

        <main className="app-content">
          {avisoInactividad && (
            <div style={{ marginBottom: 20 }}>
              <Alert variant="warning" title="Tu sesión expirará pronto por inactividad">
                Por seguridad, tu sesión se cerrará automáticamente tras 30 minutos sin actividad.{' '}
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  style={{ marginLeft: 8 }}
                  onClick={descartarAvisoInactividad}
                >
                  Continuar sesión
                </button>
              </Alert>
            </div>
          )}
          {children}
        </main>
      </div>
    </div>
  );
}
