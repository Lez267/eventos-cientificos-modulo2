import { useEffect, useState } from 'react';
import { Bell, Check } from 'lucide-react';
import { apiRequest, formatDateTime } from '../../api/client';
import type { NotificacionDto } from '../../types/api';
import { AppShell } from '../../components/layout/AppShell';
import { Alert } from '../../components/feedback/Alert';

export function NotificacionesEvaluadorPage() {
  const [lista, setLista] = useState<NotificacionDto[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const cargar = () => {
    setCargando(true);
    apiRequest<NotificacionDto[]>('/api/v1/evaluador/notificaciones')
      .then((res) => setLista(res.datos))
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  };

  useEffect(() => {
    cargar();
  }, []);

  const marcarLeida = async (id: number) => {
    try {
      await apiRequest<void>(`/api/v1/evaluador/notificaciones/${id}/leida`, { method: 'PATCH' });
      setLista((prev) => prev.map((n) => (n.idNotificacion === id ? { ...n, leida: true } : n)));
    } catch {
      // silencioso
    }
  };

  return (
    <AppShell area="evaluador">
      <div className="page-header">
        <div>
          <h1>Mis notificaciones</h1>
          <p className="page-header-desc">
            Historial de comunicaciones oficiales enviadas por la plataforma sobre tu participación como evaluador.
          </p>
        </div>
      </div>

      {error && (
        <div style={{ marginBottom: 16 }}>
          <Alert variant="danger">{error}</Alert>
        </div>
      )}

      {cargando && <div className="card">Cargando notificaciones...</div>}

      {!cargando && lista.length === 0 && (
        <div className="card" style={{ textAlign: 'center', padding: 36 }}>
          <Bell size={28} color="var(--color-muted)" aria-hidden="true" />
          <h3 style={{ marginTop: 10 }}>No tienes notificaciones</h3>
        </div>
      )}

      {!cargando && lista.length > 0 && (
        <div style={{ display: 'grid', gap: 14 }}>
          {lista.map((n) => (
            <article
              key={n.idNotificacion}
              className="card"
              style={{
                borderLeft: n.leida ? '4px solid var(--color-border)' : '4px solid var(--color-blue)',
              }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 12, flexWrap: 'wrap' }}>
                <div>
                  <h3>{n.asunto}</h3>
                  <div className="text-muted" style={{ marginTop: 2 }}>{formatDateTime(n.fechaEnvio)}</div>
                </div>
                {!n.leida && (
                  <button type="button" className="btn btn-secondary btn-sm" onClick={() => marcarLeida(n.idNotificacion)}>
                    <Check size={14} aria-hidden="true" />
                    Marcar como leída
                  </button>
                )}
              </div>
              <p style={{ marginTop: 12, whiteSpace: 'pre-line' }}>{n.mensaje}</p>
            </article>
          ))}
        </div>
      )}
    </AppShell>
  );
}
