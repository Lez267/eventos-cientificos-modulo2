import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Lock, LogIn } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { PublicLayout } from '../../components/layout/PublicLayout';
import { Alert } from '../../components/feedback/Alert';

export function LoginPage() {
  const [correo, setCorreo] = useState('');
  const [contrasena, setContrasena] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!correo.trim() || !contrasena) {
      setError('Completa tu correo institucional y contraseña para iniciar sesión.');
      return;
    }

    setEnviando(true);
    try {
      const usuario = await login(correo.trim(), contrasena);
      if (usuario.roles.includes('ORGANIZADOR') || usuario.roles.includes('ADMINISTRADOR')) {
        navigate('/organizador/resumen', { replace: true });
      } else {
        navigate('/evaluador/perfil', { replace: true });
      }
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'No se pudo iniciar sesión.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <PublicLayout>
      <div style={{ maxWidth: 480, margin: '0 auto' }}>
        <section className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 8 }}>
            <Lock size={22} color="var(--color-navy)" aria-hidden="true" />
            <h1 style={{ fontSize: '1.5rem' }}>Iniciar sesión</h1>
          </div>
          <p className="text-muted" style={{ marginBottom: 22 }}>
            Acceso restringido para evaluadores confirmados, personal organizador y administradores.
          </p>

          <form onSubmit={handleSubmit} noValidate style={{ display: 'grid', gap: 18 }}>
            {error && <Alert variant="danger">{error}</Alert>}

            <div className="field-group">
              <label htmlFor="login-correo" className="field-label">
                Correo institucional <span className="field-required">*</span>
              </label>
              <input
                id="login-correo"
                type="email"
                className="field-input"
                placeholder="usuario@institucion.edu.mx"
                autoComplete="username"
                value={correo}
                onChange={(e) => setCorreo(e.target.value)}
                required
              />
            </div>

            <div className="field-group">
              <label htmlFor="login-pass" className="field-label">
                Contraseña <span className="field-required">*</span>
              </label>
              <input
                id="login-pass"
                type="password"
                className="field-input"
                autoComplete="current-password"
                value={contrasena}
                onChange={(e) => setContrasena(e.target.value)}
                required
              />
            </div>

            <button type="submit" className="btn btn-primary btn-block" disabled={enviando}>
              <LogIn size={18} aria-hidden="true" />
              {enviando ? 'Verificando acceso...' : 'Iniciar sesión'}
            </button>

            <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 8, fontSize: '0.88rem' }}>
              <Link to="/recuperar-contrasena">¿Olvidaste tu contraseña?</Link>
              <Link to="/registro-evaluador">Registrarme como evaluador</Link>
            </div>
          </form>
        </section>

        {import.meta.env.DEV && (
          <div className="card card-compact" style={{ marginTop: 18, background: '#f8fafc' }}>
            <div style={{ fontWeight: 600, fontSize: '0.84rem', color: 'var(--color-navy)', marginBottom: 6 }}>
              Cuentas de prueba (solo visibles en entorno local)
            </div>
            <div className="text-muted" style={{ display: 'grid', gap: 4 }}>
              <div><strong>Organizador:</strong> organizador@eventos-cientificos.org / Organizador2026!</div>
              <div><strong>Evaluadora activa:</strong> dra.martinez@uv.mx / Evaluador2026!</div>
            </div>
          </div>
        )}
      </div>
    </PublicLayout>
  );
}
