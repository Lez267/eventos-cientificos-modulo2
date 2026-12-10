import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, RefreshCw } from 'lucide-react';
import { apiRequest, formatDateTime } from '../../api/client';
import type { DashboardModulo2Dto } from '../../types/api';
import { AppShell } from '../../components/layout/AppShell';
import { Alert } from '../../components/feedback/Alert';

/**
 * Dashboard administrativo siguiendo la referencia visual de la Figura 3 del Manual de Diseño v1.0:
 * 4 tarjetas KPI superiores + distribución por categoría + actividad reciente.
 */
export function ResumenOrganizadorPage() {
  const [data, setData] = useState<DashboardModulo2Dto | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const cargar = () => {
    setCargando(true);
    setError(null);
    apiRequest<DashboardModulo2Dto>('/api/v1/organizador/dashboard')
      .then((res) => setData(res.datos))
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  };

  useEffect(() => {
    cargar();
  }, []);

  const maxCat = Math.max(
    1,
    ...(data?.porCategoria.map((c) => Math.max(c.evaluadoresAutorizados, c.solicitudesTotales)) || [1])
  );

  return (
    <AppShell area="organizador">
      <div className="page-header">
        <div>
          <h1>Resumen del evento</h1>
          <p className="page-header-desc">
            Indicadores actualizados de solicitudes y evaluadores autorizados del Módulo 2.
            {data && ` Actualizado: ${formatDateTime(data.actualizadoEn)}`}
          </p>
        </div>
        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
          <button type="button" className="btn btn-secondary" onClick={cargar} disabled={cargando}>
            <RefreshCw size={16} aria-hidden="true" />
            Actualizar indicadores
          </button>
          <Link to="/organizador/solicitudes" className="btn btn-primary">
            Revisar solicitudes
            <ArrowRight size={16} aria-hidden="true" />
          </Link>
        </div>
      </div>

      {error && (
        <div style={{ marginBottom: 20 }}>
          <Alert variant="danger">{error}</Alert>
        </div>
      )}

      {cargando && !data && <div className="card">Cargando indicadores en tiempo real...</div>}

      {data && (
        <>
          <section className="kpi-grid" aria-label="Indicadores globales">
            <div className="kpi-card">
              <div className="kpi-label">Solicitudes recibidas</div>
              <div className="kpi-value">{data.totalSolicitudes}</div>
              <div className="kpi-sub">Total histórico del evento</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Pendientes de revisión</div>
              <div className="kpi-value" style={{ color: 'var(--color-warning)' }}>
                {data.solicitudesPendientes}
              </div>
              <div className="kpi-sub">Requieren dictamen del organizador</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Evaluadores autorizados</div>
              <div className="kpi-value" style={{ color: 'var(--color-teal)' }}>
                {data.evaluadoresAutorizados}
              </div>
              <div className="kpi-sub">
                {data.solicitudesAprobadasPorConfirmar} aprobados pendientes de confirmar
              </div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Instituciones participantes</div>
              <div className="kpi-value">{data.institucionesUnicas}</div>
              <div className="kpi-sub">Diversidad institucional registrada</div>
            </div>
          </section>

          <div className="dashboard-split">
            <section className="card">
              <div style={{ marginBottom: 16 }}>
                <h2>Evaluadores por categoría</h2>
                <p className="text-muted">
                  Evaluadores activos listos para asignación frente al total de solicitudes por categoría.
                </p>
              </div>
              <div style={{ display: 'grid', gap: 10 }}>
                {data.porCategoria.map((item) => {
                  const pct = Math.round((item.evaluadoresAutorizados / maxCat) * 100);
                  return (
                    <div key={item.idCategoria} className="bar-row">
                      <div style={{ fontWeight: 600, fontSize: '0.9rem', color: 'var(--color-navy)' }}>
                        {item.categoria}
                      </div>
                      <div className="bar-track" role="img" aria-label={`${item.categoria}: ${item.evaluadoresAutorizados} evaluadores activos`}>
                        <div className="bar-fill" style={{ width: `${Math.max(pct, item.evaluadoresAutorizados > 0 ? 8 : 0)}%` }} />
                      </div>
                      <div style={{ textAlign: 'right', fontSize: '0.85rem', fontWeight: 600 }}>
                        {item.evaluadoresAutorizados}{' '}
                        <span className="text-muted">/ {item.solicitudesTotales}</span>
                      </div>
                    </div>
                  );
                })}
              </div>
            </section>

            <section className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
                <h2>Actividad reciente</h2>
                <Link to="/organizador/auditoria" style={{ fontSize: '0.85rem', fontWeight: 600 }}>
                  Ver bitácora
                </Link>
              </div>
              {data.actividadReciente.length === 0 ? (
                <p className="text-muted">Aún no hay eventos registrados en la bitácora.</p>
              ) : (
                <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'grid', gap: 12 }}>
                  {data.actividadReciente.slice(0, 6).map((act) => (
                    <li
                      key={act.idAuditoria}
                      style={{
                        borderBottom: '1px solid var(--color-border-subtle)',
                        paddingBottom: 10,
                        fontSize: '0.88rem',
                      }}
                    >
                      <div style={{ fontWeight: 600, color: 'var(--color-navy)' }}>
                        {act.accion.replaceAll('_', ' ')}
                      </div>
                      <div className="text-muted">{act.detalles}</div>
                      <div className="text-muted" style={{ fontSize: '0.76rem', marginTop: 2 }}>
                        {formatDateTime(act.fecha)}
                      </div>
                    </li>
                  ))}
                </ul>
              )}
            </section>
          </div>
        </>
      )}
    </AppShell>
  );
}
