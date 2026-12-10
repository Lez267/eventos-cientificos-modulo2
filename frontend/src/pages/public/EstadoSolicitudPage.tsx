import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { Search } from 'lucide-react';
import { apiRequest, formatDateTime } from '../../api/client';
import type { EstadoSolicitudDto } from '../../types/api';
import { PublicLayout } from '../../components/layout/PublicLayout';
import { Alert } from '../../components/feedback/Alert';
import { StatusBadge } from '../../components/feedback/StatusBadge';

export function EstadoSolicitudPage() {
  const [folio, setFolio] = useState('');
  const [correo, setCorreo] = useState('');
  const [resultado, setResultado] = useState<EstadoSolicitudDto | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setResultado(null);

    if (!folio.trim() || !correo.trim()) {
      setError('Completa el folio de seguimiento y tu correo institucional para consultar.');
      return;
    }

    setEnviando(true);
    try {
      const res = await apiRequest<EstadoSolicitudDto>('/api/v1/public/evaluadores/estado', {
        method: 'POST',
        body: JSON.stringify({ folio: folio.trim(), correo: correo.trim() }),
      });
      setResultado(res.datos);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'No se pudo consultar el estado de la solicitud.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <PublicLayout>
      <div style={{ maxWidth: 680, margin: '0 auto' }}>
        <div className="page-header">
          <div>
            <h1>Estado de solicitud de evaluador</h1>
            <p className="page-header-desc">
              Ingresa tu folio de seguimiento y el correo institucional con el que enviaste tu registro.
            </p>
          </div>
        </div>

        <section className="card" style={{ marginBottom: 24 }}>
          <form onSubmit={handleSubmit} noValidate style={{ display: 'grid', gap: 18 }}>
            {error && <Alert variant="danger">{error}</Alert>}

            <div className="field-group">
              <label htmlFor="folio" className="field-label">
                Folio de seguimiento <span className="field-required">*</span>
              </label>
              <input
                id="folio"
                type="text"
                className="field-input"
                placeholder="Ejemplo: EV-26-DEMO02"
                value={folio}
                onChange={(e) => setFolio(e.target.value)}
                required
              />
              <span className="field-help">
                El folio se entrega al concluir tu registro público y se envía a tu correo institucional.
              </span>
            </div>

            <div className="field-group">
              <label htmlFor="correo-estado" className="field-label">
                Correo institucional <span className="field-required">*</span>
              </label>
              <input
                id="correo-estado"
                type="email"
                className="field-input"
                placeholder="nombre.apellido@institucion.edu.mx"
                value={correo}
                onChange={(e) => setCorreo(e.target.value)}
                required
              />
            </div>

            <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
              <button type="submit" className="btn btn-primary" disabled={enviando}>
                <Search size={18} aria-hidden="true" />
                {enviando ? 'Consultando...' : 'Consultar estado'}
              </button>
              <Link to="/" className="btn btn-secondary">
                Volver al inicio
              </Link>
            </div>
          </form>
        </section>

        {resultado && (
          <section className="card" aria-live="polite">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12, marginBottom: 16 }}>
              <div>
                <div className="text-muted">Folio {resultado.folio}</div>
                <h2 style={{ marginTop: 2 }}>{resultado.nombreAspirante}</h2>
              </div>
              <StatusBadge estado={resultado.estado} />
            </div>

            <div style={{ marginBottom: 18 }}>
              <Alert
                variant={
                  resultado.estado === 'CONFIRMADA'
                    ? 'success'
                    : resultado.estado === 'RECHAZADA'
                      ? 'danger'
                      : resultado.estado === 'APROBADA'
                        ? 'info'
                        : 'warning'
                }
              >
                {resultado.mensajeOrientacion}
              </Alert>
            </div>

            <dl style={{ display: 'grid', gap: 10, margin: 0 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border-subtle)', paddingBottom: 8 }}>
                <dt className="text-muted">Fecha de solicitud</dt>
                <dd style={{ margin: 0, fontWeight: 500 }}>{formatDateTime(resultado.fechaSolicitud)}</dd>
              </div>
              {resultado.fechaRespuesta && (
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border-subtle)', paddingBottom: 8 }}>
                  <dt className="text-muted">Fecha de dictamen</dt>
                  <dd style={{ margin: 0, fontWeight: 500 }}>{formatDateTime(resultado.fechaRespuesta)}</dd>
                </div>
              )}
              {resultado.observaciones && (
                <div>
                  <dt className="text-muted" style={{ marginBottom: 4 }}>Observaciones del organizador</dt>
                  <dd style={{ margin: 0, background: 'var(--color-surface)', padding: 12, borderRadius: 8 }}>
                    {resultado.observaciones}
                  </dd>
                </div>
              )}
            </dl>

            {resultado.estado === 'CONFIRMADA' && (
              <div style={{ marginTop: 20 }}>
                <Link to="/login" className="btn btn-primary">
                  Acceder a plataforma
                </Link>
              </div>
            )}
          </section>
        )}
      </div>
    </PublicLayout>
  );
}
