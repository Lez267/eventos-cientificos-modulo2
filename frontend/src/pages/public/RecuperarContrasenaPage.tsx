import React, { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { KeyRound } from 'lucide-react';
import { apiRequest } from '../../api/client';
import { PublicLayout } from '../../components/layout/PublicLayout';
import { Alert } from '../../components/feedback/Alert';

export function RecuperarContrasenaPage() {
  const [params] = useSearchParams();
  const token = params.get('token');

  const [correo, setCorreo] = useState('');
  const [nuevaContrasena, setNuevaContrasena] = useState('');
  const [confirmar, setConfirmar] = useState('');
  const [mensaje, setMensaje] = useState<string | null>(null);
  const [enlaceDev, setEnlaceDev] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  const handleSolicitar = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setMensaje(null);
    setEnlaceDev(null);
    setEnviando(true);
    try {
      const res = await apiRequest<{ enlaceDesarrollo?: string }>('/api/v1/auth/recuperar-contrasena', {
        method: 'POST',
        body: JSON.stringify({ correo: correo.trim() }),
      });
      setMensaje(res.mensaje);
      if (res.datos?.enlaceDesarrollo) {
        setEnlaceDev(res.datos.enlaceDesarrollo);
      }
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'No se pudo procesar la solicitud.');
    } finally {
      setEnviando(false);
    }
  };

  const handleRestablecer = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setMensaje(null);
    if (nuevaContrasena !== confirmar) {
      setError('Las contraseñas no coinciden.');
      return;
    }
    setEnviando(true);
    try {
      const res = await apiRequest<void>('/api/v1/auth/restablecer-contrasena', {
        method: 'POST',
        body: JSON.stringify({ token, nuevaContrasena }),
      });
      setMensaje(res.mensaje);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'No se pudo restablecer la contraseña.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <PublicLayout>
      <div style={{ maxWidth: 500, margin: '0 auto' }}>
        <section className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 8 }}>
            <KeyRound size={22} color="var(--color-navy)" aria-hidden="true" />
            <h1 style={{ fontSize: '1.45rem' }}>Restablecer contraseña</h1>
          </div>

          {!token ? (
            <form onSubmit={handleSolicitar} noValidate style={{ display: 'grid', gap: 16 }}>
              <p className="text-muted">
                Ingresa tu correo institucional para recibir un enlace temporal de restablecimiento.
              </p>
              {error && <Alert variant="danger">{error}</Alert>}
              {mensaje && <Alert variant="success">{mensaje}</Alert>}
              {enlaceDev && (
                <Alert variant="info" title="Enlace temporal (modo pruebas sin SMTP)">
                  <a href={enlaceDev} style={{ wordBreak: 'break-all' }}>{enlaceDev}</a>
                </Alert>
              )}

              <div className="field-group">
                <label htmlFor="rec-correo" className="field-label">
                  Correo institucional <span className="field-required">*</span>
                </label>
                <input
                  id="rec-correo"
                  type="email"
                  className="field-input"
                  value={correo}
                  onChange={(e) => setCorreo(e.target.value)}
                  required
                />
              </div>

              <button type="submit" className="btn btn-primary" disabled={enviando}>
                {enviando ? 'Enviando enlace...' : 'Enviar enlace de recuperación'}
              </button>
              <Link to="/login" className="btn btn-secondary">
                Volver al inicio de sesión
              </Link>
            </form>
          ) : (
            <form onSubmit={handleRestablecer} noValidate style={{ display: 'grid', gap: 16 }}>
              <p className="text-muted">Define tu nueva contraseña segura.</p>
              {error && <Alert variant="danger">{error}</Alert>}
              {mensaje && (
                <Alert variant="success">
                  {mensaje}{' '}
                  <Link to="/login" style={{ fontWeight: 600 }}>Ir a iniciar sesión</Link>
                </Alert>
              )}

              <div className="field-group">
                <label htmlFor="new-pass" className="field-label">
                  Nueva contraseña <span className="field-required">*</span>
                </label>
                <input
                  id="new-pass"
                  type="password"
                  className="field-input"
                  value={nuevaContrasena}
                  onChange={(e) => setNuevaContrasena(e.target.value)}
                  required
                />
                <span className="field-help">Mínimo 10 caracteres, mayúscula, minúscula, número y símbolo.</span>
              </div>

              <div className="field-group">
                <label htmlFor="new-pass-2" className="field-label">
                  Confirmar contraseña <span className="field-required">*</span>
                </label>
                <input
                  id="new-pass-2"
                  type="password"
                  className="field-input"
                  value={confirmar}
                  onChange={(e) => setConfirmar(e.target.value)}
                  required
                />
              </div>

              <button type="submit" className="btn btn-primary" disabled={enviando}>
                {enviando ? 'Guardando...' : 'Guardar nueva contraseña'}
              </button>
            </form>
          )}
        </section>
      </div>
    </PublicLayout>
  );
}
