import { useEffect, useState } from 'react';
import { Power, Users } from 'lucide-react';
import { apiRequest, formatDate, formatDateTime } from '../../api/client';
import type { EvaluadorPerfilDto } from '../../types/api';
import { AppShell } from '../../components/layout/AppShell';
import { StatusBadge } from '../../components/feedback/StatusBadge';
import { Alert } from '../../components/feedback/Alert';
import { ConfirmDialog } from '../../components/security/ConfirmDialog';

export function EvaluadoresAutorizadosPage() {
  const [evaluadores, setEvaluadores] = useState<EvaluadorPerfilDto[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [mensaje, setMensaje] = useState<string | null>(null);
  const [objetivo, setObjetivo] = useState<EvaluadorPerfilDto | null>(null);
  const [procesando, setProcesando] = useState(false);

  const cargar = () => {
    setCargando(true);
    setError(null);
    apiRequest<EvaluadorPerfilDto[]>('/api/v1/organizador/evaluadores')
      .then((res) => setEvaluadores(res.datos))
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  };

  useEffect(() => {
    cargar();
  }, []);

  const confirmarCambioEstado = async () => {
    if (!objetivo) return;
    setProcesando(true);
    setError(null);
    setMensaje(null);
    try {
      const res = await apiRequest<EvaluadorPerfilDto>(
        `/api/v1/organizador/evaluadores/${objetivo.idEvaluador}/estado`,
        {
          method: 'PATCH',
          body: JSON.stringify({ activo: !objetivo.activo }),
        }
      );
      setMensaje(res.mensaje);
      setObjetivo(null);
      cargar();
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'No se pudo actualizar el estado del evaluador.');
      setObjetivo(null);
    } finally {
      setProcesando(false);
    }
  };

  return (
    <AppShell area="organizador">
      <div className="page-header">
        <div>
          <h1>Evaluadores autorizados</h1>
          <p className="page-header-desc">
            Directorio de evaluadores confirmados disponibles para el Módulo 3 (Asignación y evaluación), incluyendo institución, categorías y fechas de disponibilidad.
          </p>
        </div>
      </div>

      {error && (
        <div style={{ marginBottom: 16 }}>
          <Alert variant="danger">{error}</Alert>
        </div>
      )}
      {mensaje && (
        <div style={{ marginBottom: 16 }}>
          <Alert variant="success">{mensaje}</Alert>
        </div>
      )}

      <section className="card" style={{ padding: 0, overflow: 'hidden' }}>
        {cargando && <div style={{ padding: 24 }}>Cargando directorio de evaluadores...</div>}

        {!cargando && evaluadores.length === 0 && (
          <div style={{ padding: 36, textAlign: 'center' }}>
            <Users size={28} color="var(--color-muted)" aria-hidden="true" />
            <h3 style={{ marginTop: 10 }}>Aún no hay evaluadores confirmados</h3>
            <p className="text-muted">
              Cuando un aspirante aprobado confirme su invitación, aparecerá automáticamente en este directorio.
            </p>
          </div>
        )}

        {!cargando && evaluadores.length > 0 && (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Evaluador</th>
                    <th>Institución</th>
                    <th>Áreas</th>
                    <th>Categorías</th>
                    <th>Disponibilidad</th>
                    <th>Estado</th>
                    <th>Acción</th>
                  </tr>
                </thead>
                <tbody>
                  {evaluadores.map((ev) => (
                    <tr key={ev.idEvaluador}>
                      <td>
                        <div style={{ fontWeight: 600 }}>{ev.nombreCompleto}</div>
                        <div className="text-muted">{ev.correo}</div>
                      </td>
                      <td>
                        <div>{ev.institucion}</div>
                        <div className="text-muted">{ev.gradoAcademico}</div>
                      </td>
                      <td>{ev.areasFormacion.join(', ')}</td>
                      <td>{ev.categorias.map((c) => c.nombre).join(', ')}</td>
                      <td>
                        {ev.disponibilidades.map((d) => (
                          <div key={d.idDisponibilidad} className="text-muted">
                            {formatDate(d.fechaInicio)} – {formatDate(d.fechaFin)}
                          </div>
                        ))}
                      </td>
                      <td>
                        <StatusBadge estado={ev.activo ? 'ACTIVO' : 'INACTIVO'} />
                        <div className="text-muted" style={{ fontSize: '0.75rem', marginTop: 4 }}>
                          {formatDateTime(ev.fechaAutorizacion)}
                        </div>
                      </td>
                      <td>
                        <button
                          type="button"
                          className={`btn btn-sm ${ev.activo ? 'btn-secondary' : 'btn-success'}`}
                          onClick={() => setObjetivo(ev)}
                        >
                          <Power size={14} aria-hidden="true" />
                          {ev.activo ? 'Desactivar' : 'Reactivar'}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="mobile-cards" style={{ padding: 16 }}>
              {evaluadores.map((ev) => (
                <article
                  key={ev.idEvaluador}
                  style={{
                    border: '1px solid var(--color-border-subtle)',
                    borderRadius: 10,
                    padding: 14,
                    display: 'grid',
                    gap: 8,
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                    <strong>{ev.nombreCompleto}</strong>
                    <StatusBadge estado={ev.activo ? 'ACTIVO' : 'INACTIVO'} />
                  </div>
                  <div className="text-muted">{ev.institucion} · {ev.correo}</div>
                  <div className="text-muted">Categorías: {ev.categorias.map((c) => c.nombre).join(', ')}</div>
                  <button
                    type="button"
                    className={`btn btn-sm btn-block ${ev.activo ? 'btn-secondary' : 'btn-success'}`}
                    onClick={() => setObjetivo(ev)}
                  >
                    <Power size={14} aria-hidden="true" />
                    {ev.activo ? 'Desactivar evaluador' : 'Reactivar evaluador'}
                  </button>
                </article>
              ))}
            </div>
          </>
        )}
      </section>

      <ConfirmDialog
        open={objetivo !== null}
        title={objetivo?.activo ? '¿Desactivar evaluador?' : '¿Reactivar evaluador?'}
        description={
          objetivo?.activo
            ? `El evaluador ${objetivo.nombreCompleto} dejará de aparecer como disponible para nuevas asignaciones. Esta acción quedará registrada en auditoría.`
            : `El evaluador ${objetivo?.nombreCompleto} volverá a estar habilitado para asignaciones del evento.`
        }
        confirmLabel={objetivo?.activo ? 'Confirmar desactivación' : 'Confirmar reactivación'}
        variant={objetivo?.activo ? 'danger' : 'success'}
        loading={procesando}
        onConfirm={confirmarCambioEstado}
        onCancel={() => setObjetivo(null)}
      />
    </AppShell>
  );
}
