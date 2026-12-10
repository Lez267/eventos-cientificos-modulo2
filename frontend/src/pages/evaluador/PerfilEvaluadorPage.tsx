import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CalendarClock, Pencil, ShieldCheck } from 'lucide-react';
import { apiRequest, formatDate, formatDateTime } from '../../api/client';
import type { EvaluadorPerfilDto } from '../../types/api';
import { AppShell } from '../../components/layout/AppShell';
import { StatusBadge } from '../../components/feedback/StatusBadge';
import { Alert } from '../../components/feedback/Alert';

export function PerfilEvaluadorPage() {
  const [perfil, setPerfil] = useState<EvaluadorPerfilDto | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    apiRequest<EvaluadorPerfilDto>('/api/v1/evaluador/perfil')
      .then((res) => setPerfil(res.datos))
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  }, []);

  return (
    <AppShell area="evaluador">
      <div className="page-header">
        <div>
          <h1>Mi perfil de evaluador</h1>
          <p className="page-header-desc">
            Consulta tu estado de autorización, perfil académico, categorías de especialidad y disponibilidad vigente.
          </p>
        </div>
        <Link to="/evaluador/preferencias" className="btn btn-primary">
          <Pencil size={16} aria-hidden="true" />
          Editar preferencias y disponibilidad
        </Link>
      </div>

      {error && (
        <div style={{ marginBottom: 20 }}>
          <Alert variant="danger">{error}</Alert>
        </div>
      )}

      {cargando && <div className="card">Cargando información de tu perfil...</div>}

      {perfil && (
        <div style={{ display: 'grid', gap: 22 }}>
          <section className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12, marginBottom: 18 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                <ShieldCheck size={22} color="var(--color-teal)" aria-hidden="true" />
                <div>
                  <h2>{perfil.nombreCompleto}</h2>
                  <div className="text-muted">Autorizado el {formatDateTime(perfil.fechaAutorizacion)}</div>
                </div>
              </div>
              <StatusBadge estado={perfil.activo ? 'ACTIVO' : 'INACTIVO'} />
            </div>

            <div className="form-grid" style={{ gap: 16 }}>
              <div>
                <div className="text-muted">Correo institucional</div>
                <div style={{ fontWeight: 600 }}>{perfil.correo}</div>
              </div>
              <div>
                <div className="text-muted">Teléfono</div>
                <div style={{ fontWeight: 600 }}>{perfil.telefono || '—'}</div>
              </div>
              <div>
                <div className="text-muted">Institución</div>
                <div style={{ fontWeight: 600 }}>{perfil.institucion}</div>
              </div>
              <div>
                <div className="text-muted">Grado académico</div>
                <div style={{ fontWeight: 600 }}>{perfil.gradoAcademico}</div>
              </div>
              <div>
                <div className="text-muted">Áreas de formación</div>
                <div style={{ fontWeight: 600 }}>{perfil.areasFormacion.join(', ')}</div>
              </div>
              <div>
                <div className="text-muted">Línea de investigación</div>
                <div style={{ fontWeight: 600 }}>{perfil.lineaInvestigacion}</div>
              </div>
              <div className="form-grid-full">
                <div className="text-muted" style={{ marginBottom: 4 }}>Semblanza académica</div>
                <div style={{ background: 'var(--color-surface)', padding: 14, borderRadius: 8 }}>
                  {perfil.perfilAcademico}
                </div>
              </div>
            </div>
          </section>

          <div className="form-grid">
            <section className="card">
              <h2 style={{ marginBottom: 12 }}>Categorías de evaluación</h2>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                {perfil.categorias.map((c) => (
                  <span key={c.idCategoria} className="status-badge status-success">
                    {c.nombre}
                  </span>
                ))}
              </div>
            </section>

            <section className="card">
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 12 }}>
                <CalendarClock size={18} color="var(--color-blue)" aria-hidden="true" />
                <h2>Disponibilidad registrada</h2>
              </div>
              <ul style={{ margin: 0, paddingLeft: 18, display: 'grid', gap: 6 }}>
                {perfil.disponibilidades.map((d) => (
                  <li key={d.idDisponibilidad}>
                    {formatDate(d.fechaInicio)} al {formatDate(d.fechaFin)}
                  </li>
                ))}
              </ul>
            </section>
          </div>
        </div>
      )}
    </AppShell>
  );
}
