import { useEffect, useState } from 'react';
import { RefreshCw, Shield } from 'lucide-react';
import { apiRequest, formatDateTime } from '../../api/client';
import type { ActividadRecienteDto } from '../../types/api';
import { AppShell } from '../../components/layout/AppShell';
import { Alert } from '../../components/feedback/Alert';

export function AuditoriaPage() {
  const [registros, setRegistros] = useState<ActividadRecienteDto[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const cargar = () => {
    setCargando(true);
    setError(null);
    apiRequest<ActividadRecienteDto[]>('/api/v1/organizador/auditoria?limite=50')
      .then((res) => setRegistros(res.datos))
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  };

  useEffect(() => {
    cargar();
  }, []);

  return (
    <AppShell area="organizador">
      <div className="page-header">
        <div>
          <h1>Bitácora de auditoría</h1>
          <p className="page-header-desc">
            Registro de solo inserción con trazabilidad de solicitudes, aprobaciones, rechazos, activaciones e intentos no autorizados.
          </p>
        </div>
        <button type="button" className="btn btn-secondary" onClick={cargar} disabled={cargando}>
          <RefreshCw size={16} aria-hidden="true" />
          Actualizar bitácora
        </button>
      </div>

      {error && (
        <div style={{ marginBottom: 16 }}>
          <Alert variant="danger">{error}</Alert>
        </div>
      )}

      <section className="card" style={{ padding: 0, overflow: 'hidden' }}>
        {cargando && <div style={{ padding: 24 }}>Cargando registros de auditoría...</div>}

        {!cargando && registros.length > 0 && (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Fecha y hora</th>
                    <th>Acción</th>
                    <th>Tabla / Recurso</th>
                    <th>Detalles</th>
                  </tr>
                </thead>
                <tbody>
                  {registros.map((r) => (
                    <tr key={r.idAuditoria}>
                      <td className="text-muted" style={{ whiteSpace: 'nowrap' }}>
                        {formatDateTime(r.fecha)}
                      </td>
                      <td>
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: 6, fontWeight: 600, color: 'var(--color-navy)' }}>
                          <Shield size={14} color="var(--color-teal)" aria-hidden="true" />
                          {r.accion}
                        </span>
                      </td>
                      <td style={{ fontFamily: 'monospace', fontSize: '0.85rem' }}>{r.tablaAfectada}</td>
                      <td>{r.detalles}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="mobile-cards" style={{ padding: 16 }}>
              {registros.map((r) => (
                <article
                  key={r.idAuditoria}
                  style={{
                    border: '1px solid var(--color-border-subtle)',
                    borderRadius: 10,
                    padding: 12,
                    display: 'grid',
                    gap: 4,
                  }}
                >
                  <div style={{ fontWeight: 600, color: 'var(--color-navy)' }}>{r.accion}</div>
                  <div style={{ fontSize: '0.88rem' }}>{r.detalles}</div>
                  <div className="text-muted">{r.tablaAfectada} · {formatDateTime(r.fecha)}</div>
                </article>
              ))}
            </div>
          </>
        )}
      </section>
    </AppShell>
  );
}
