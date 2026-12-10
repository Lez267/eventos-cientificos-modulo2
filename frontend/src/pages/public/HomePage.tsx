import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Calendar,
  CheckCircle2,
  ClipboardList,
  Lock,
  Search,
  ShieldCheck,
  UserPlus,
} from 'lucide-react';
import { apiRequest, formatDate } from '../../api/client';
import type { AreaDto, CategoriaDto, EventoDto } from '../../types/api';
import { PublicLayout } from '../../components/layout/PublicLayout';
import { StatusBadge } from '../../components/feedback/StatusBadge';
import { Alert } from '../../components/feedback/Alert';

export function HomePage() {
  const [evento, setEvento] = useState<EventoDto | null>(null);
  const [categorias, setCategorias] = useState<CategoriaDto[]>([]);
  const [areas, setAreas] = useState<AreaDto[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [cargando, setCargando] = useState(true);

  useEffect(() => {
    Promise.all([
      apiRequest<EventoDto>('/api/v1/public/evento'),
      apiRequest<CategoriaDto[]>('/api/v1/public/categorias'),
      apiRequest<AreaDto[]>('/api/v1/public/areas'),
    ])
      .then(([evRes, catRes, areaRes]) => {
        setEvento(evRes.datos);
        setCategorias(catRes.datos);
        setAreas(areaRes.datos);
      })
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  }, []);

  return (
    <PublicLayout>
      {error && (
        <div style={{ marginBottom: 24 }}>
          <Alert variant="danger" title="No se pudo cargar la información del evento">
            {error}
          </Alert>
        </div>
      )}

      {/* Bloque principal de convocatoria (Manual §8.1) */}
      <section className="card" style={{ marginBottom: 28, borderTop: '4px solid var(--color-navy)' }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: 12, marginBottom: 14 }}>
          <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--color-teal)', letterSpacing: '0.03em' }}>
            CONVOCATORIA OFICIAL DE EVALUADORES
          </span>
          {evento && (
            <StatusBadge estado={evento.registroAbierto ? 'ACTIVO' : 'CERRADO'} />
          )}
        </div>

        <h1 style={{ marginBottom: 12 }}>
          {cargando ? 'Cargando convocatoria...' : evento?.nombre || 'Evento de Divulgación Científica'}
        </h1>

        <p style={{ color: 'var(--color-muted)', maxWidth: 820, marginBottom: 24 }}>
          {evento?.descripcion ||
            'Plataforma segura para el registro, validación y confirmación de evaluadores científicos.'}
        </p>

        {evento && !evento.registroAbierto && (
          <div style={{ marginBottom: 20 }}>
            <Alert variant="warning" title="Periodo de registro cerrado">
              El periodo de registro ha finalizado. Ya no es posible enviar nuevos registros. Si ya cuentas con una solicitud, puedes consultar su estado.
            </Alert>
          </div>
        )}

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12 }}>
          {evento?.registroAbierto !== false ? (
            <Link to="/registro-evaluador" className="btn btn-primary">
              <UserPlus size={18} aria-hidden="true" />
              Registrarse como evaluador
            </Link>
          ) : (
            <button type="button" className="btn btn-primary" disabled>
              <Lock size={18} aria-hidden="true" />
              Registro cerrado
            </button>
          )}
          <Link to="/estado-solicitud" className="btn btn-secondary">
            <Search size={18} aria-hidden="true" />
            Consultar estado de solicitud
          </Link>
        </div>
      </section>

      {/* Fechas y proceso */}
      <div className="form-grid" style={{ marginBottom: 28 }}>
        <section className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 14 }}>
            <Calendar size={20} color="var(--color-blue)" aria-hidden="true" />
            <h2>Fechas del evento</h2>
          </div>
          <dl style={{ display: 'grid', gap: 12, margin: 0 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border-subtle)', paddingBottom: 10 }}>
              <dt className="text-muted">Periodo de registro</dt>
              <dd style={{ margin: 0, fontWeight: 600 }}>
                {evento ? `${formatDate(evento.fechaInicioRegistro)} – ${formatDate(evento.fechaFinRegistro)}` : '—'}
              </dd>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border-subtle)', paddingBottom: 10 }}>
              <dt className="text-muted">Desarrollo del evento</dt>
              <dd style={{ margin: 0, fontWeight: 600 }}>
                {evento ? `${formatDate(evento.fechaInicio)} – ${formatDate(evento.fechaFin)}` : '—'}
              </dd>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <dt className="text-muted">Estado de convocatoria</dt>
              <dd style={{ margin: 0, fontWeight: 600 }}>
                {evento?.registroAbierto ? 'Recepción abierta' : 'Recepción cerrada'}
              </dd>
            </div>
          </dl>
        </section>

        <section className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 14 }}>
            <ShieldCheck size={20} color="var(--color-teal)" aria-hidden="true" />
            <h2>Proceso de validación segura</h2>
          </div>
          <ol style={{ margin: 0, paddingLeft: 20, display: 'grid', gap: 10, fontSize: '0.94rem' }}>
            <li>Envías tu solicitud con tu perfil académico, categorías y disponibilidad.</li>
            <li>Tu registro queda en estado <strong>Pendiente / En revisión</strong> (no otorga privilegios automáticamente).</li>
            <li>El comité organizador revisa tu solicitud y te notifica por correo institucional.</li>
            <li>Al ser aprobado, recibes un enlace seguro de un solo uso para confirmar tu participación y activar tu cuenta.</li>
          </ol>
        </section>
      </div>

      {/* Catálogos compartidos: Categorías y Áreas */}
      <div className="form-grid">
        <section className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 14 }}>
            <ClipboardList size={20} color="var(--color-navy)" aria-hidden="true" />
            <h2>Categorías de participación</h2>
          </div>
          <div style={{ display: 'grid', gap: 10 }}>
            {categorias.map((c) => (
              <div
                key={c.idCategoria}
                style={{
                  padding: '10px 14px',
                  borderRadius: 8,
                  background: 'var(--color-surface)',
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  gap: 12,
                }}
              >
                <strong style={{ color: 'var(--color-navy)' }}>{c.nombre}</strong>
                <span className="text-muted">{c.descripcion}</span>
              </div>
            ))}
          </div>
        </section>

        <section className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 14 }}>
            <CheckCircle2 size={20} color="var(--color-teal)" aria-hidden="true" />
            <h2>Áreas científicas del evento</h2>
          </div>
          <div style={{ display: 'grid', gap: 10 }}>
            {areas.map((a) => (
              <div
                key={a.codigo}
                style={{
                  padding: '10px 14px',
                  borderRadius: 8,
                  background: 'var(--color-surface)',
                  display: 'flex',
                  alignItems: 'center',
                  gap: 12,
                }}
              >
                <span
                  style={{
                    fontWeight: 700,
                    fontSize: '0.82rem',
                    color: 'var(--color-white)',
                    background: 'var(--color-navy)',
                    padding: '3px 8px',
                    borderRadius: 6,
                    minWidth: 36,
                    textAlign: 'center',
                  }}
                >
                  {a.codigo}
                </span>
                <span>{a.nombre}</span>
              </div>
            ))}
          </div>
        </section>
      </div>
    </PublicLayout>
  );
}
