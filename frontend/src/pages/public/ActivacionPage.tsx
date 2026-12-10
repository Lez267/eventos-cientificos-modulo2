import { Link, useLocation } from 'react-router-dom';
import { CheckCircle2, LogIn } from 'lucide-react';
import { PublicLayout } from '../../components/layout/PublicLayout';
import type { ActivacionResponse } from '../../types/api';
import { formatDateTime } from '../../api/client';

export function ActivacionPage() {
  const location = useLocation();
  const state = location.state as { activacion?: ActivacionResponse } | null;
  const activacion = state?.activacion;

  return (
    <PublicLayout>
      <div style={{ maxWidth: 640, margin: '0 auto' }}>
        <section className="card" style={{ textAlign: 'center', padding: 36 }}>
          <div
            style={{
              width: 60,
              height: 60,
              borderRadius: '50%',
              background: 'var(--color-teal-soft)',
              color: 'var(--color-teal)',
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              marginBottom: 16,
            }}
          >
            <CheckCircle2 size={32} aria-hidden="true" />
          </div>

          <h1 style={{ marginBottom: 10 }}>Cuenta de evaluador habilitada</h1>
          <p className="text-muted" style={{ marginBottom: 24, maxWidth: 480, marginInline: 'auto' }}>
            Tu participación ha sido confirmada y tus permisos de evaluador se activaron de forma segura. Ya puedes acceder a tu panel.
          </p>

          {activacion && (
            <div
              style={{
                textAlign: 'left',
                background: 'var(--color-surface)',
                padding: 16,
                borderRadius: 10,
                marginBottom: 24,
                display: 'grid',
                gap: 8,
                fontSize: '0.92rem',
              }}
            >
              <div><strong>Nombre:</strong> {activacion.nombreCompleto}</div>
              <div><strong>Correo institucional:</strong> {activacion.correo}</div>
              <div><strong>Folio:</strong> {activacion.folio}</div>
              <div><strong>Fecha de activación:</strong> {formatDateTime(activacion.fechaAutorizacion)}</div>
            </div>
          )}

          <div style={{ display: 'flex', justifyContent: 'center', gap: 12, flexWrap: 'wrap' }}>
            <Link to="/login" className="btn btn-primary">
              <LogIn size={18} aria-hidden="true" />
              Acceder a plataforma
            </Link>
            <Link to="/" className="btn btn-secondary">
              Volver al inicio
            </Link>
          </div>
        </section>
      </div>
    </PublicLayout>
  );
}
