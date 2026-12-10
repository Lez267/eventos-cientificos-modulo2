import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Calendar, CheckCircle2, Lock, ShieldCheck, XCircle } from 'lucide-react';
import { apiRequest, formatDate, formatDateTime } from '../../api/client';
import type { ActivacionResponse, InvitacionInfoDto } from '../../types/api';
import { PublicLayout } from '../../components/layout/PublicLayout';
import { Alert } from '../../components/feedback/Alert';
import { ConfirmDialog } from '../../components/security/ConfirmDialog';

export function ConfirmarInvitacionPage() {
  const [params] = useSearchParams();
  const token = params.get('token') || '';
  const navigate = useNavigate();

  const [info, setInfo] = useState<InvitacionInfoDto | null>(null);
  const [cargando, setCargando] = useState(true);
  const [errorCarga, setErrorCarga] = useState<string | null>(null);

  const [contrasena, setContrasena] = useState('');
  const [confirmarContrasena, setConfirmarContrasena] = useState('');
  const [errorForm, setErrorForm] = useState<string | null>(null);
  const [procesando, setProcesando] = useState(false);

  const [modalDeclinar, setModalDeclinar] = useState(false);
  const [motivoDeclinar, setMotivoDeclinar] = useState('');
  const [declinada, setDeclinada] = useState(false);

  useEffect(() => {
    if (!token) {
      setErrorCarga('No se proporcionó un enlace válido de confirmación.');
      setCargando(false);
      return;
    }
    apiRequest<InvitacionInfoDto>(`/api/v1/public/evaluadores/invitaciones/${encodeURIComponent(token)}`)
      .then((res) => setInfo(res.datos))
      .catch((err) => setErrorCarga(err.message))
      .finally(() => setCargando(false));
  }, [token]);

  const handleConfirmar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorForm(null);

    if (contrasena.length < 10) {
      setErrorForm('La contraseña debe tener al menos 10 caracteres, incluyendo mayúscula, minúscula, número y símbolo.');
      return;
    }
    if (contrasena !== confirmarContrasena) {
      setErrorForm('Las contraseñas ingresadas no coinciden.');
      return;
    }

    setProcesando(true);
    try {
      const res = await apiRequest<ActivacionResponse>('/api/v1/public/evaluadores/invitaciones/confirmar', {
        method: 'POST',
        body: JSON.stringify({ token, contrasena }),
      });
      navigate('/activacion', { state: { activacion: res.datos }, replace: true });
    } catch (err: unknown) {
      setErrorForm(err instanceof Error ? err.message : 'No se pudo completar la confirmación.');
    } finally {
      setProcesando(false);
    }
  };

  const handleDeclinar = async () => {
    setProcesando(true);
    try {
      await apiRequest<void>('/api/v1/public/evaluadores/invitaciones/declinar', {
        method: 'POST',
        body: JSON.stringify({ token, motivo: motivoDeclinar }),
      });
      setModalDeclinar(false);
      setDeclinada(true);
    } catch (err: unknown) {
      setErrorForm(err instanceof Error ? err.message : 'No se pudo registrar tu respuesta.');
      setModalDeclinar(false);
    } finally {
      setProcesando(false);
    }
  };

  return (
    <PublicLayout>
      <div style={{ maxWidth: 740, margin: '0 auto' }}>
        <div className="page-header">
          <div>
            <h1>Invitación y confirmación de evaluador</h1>
            <p className="page-header-desc">
              Este enlace es de un solo uso y permite confirmar tu participación y activar tu cuenta de evaluador.
            </p>
          </div>
        </div>

        {cargando && <div className="card">Verificando enlace seguro de invitación...</div>}

        {errorCarga && (
          <div className="card" style={{ display: 'grid', gap: 16 }}>
            <Alert variant="danger" title="Enlace no disponible">
              {errorCarga}
            </Alert>
            <div>
              <Link to="/" className="btn btn-secondary">
                Volver al inicio
              </Link>
            </div>
          </div>
        )}

        {declinada && (
          <div className="card" style={{ display: 'grid', gap: 16 }}>
            <Alert variant="info" title="Invitación declinada">
              Registramos que declinas participar como evaluador en esta edición. El enlace fue invalidado y no se habilitaron permisos de evaluación.
            </Alert>
            <div>
              <Link to="/" className="btn btn-secondary">
                Volver al inicio
              </Link>
            </div>
          </div>
        )}

        {info && !declinada && (
          <div style={{ display: 'grid', gap: 24 }}>
            <section className="card">
              <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 14 }}>
                <ShieldCheck size={20} color="var(--color-teal)" aria-hidden="true" />
                <h2>Información de tu invitación</h2>
              </div>
              <dl style={{ display: 'grid', gap: 10, margin: 0 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border-subtle)', paddingBottom: 8 }}>
                  <dt className="text-muted">Evento</dt>
                  <dd style={{ margin: 0, fontWeight: 600 }}>{info.nombreEvento}</dd>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border-subtle)', paddingBottom: 8 }}>
                  <dt className="text-muted">Aspirante</dt>
                  <dd style={{ margin: 0, fontWeight: 600 }}>{info.nombreAspirante} ({info.folio})</dd>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border-subtle)', paddingBottom: 8 }}>
                  <dt className="text-muted">Institución</dt>
                  <dd style={{ margin: 0 }}>{info.institucion}</dd>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border-subtle)', paddingBottom: 8 }}>
                  <dt className="text-muted">Fechas del evento</dt>
                  <dd style={{ margin: 0 }}>
                    <Calendar size={14} style={{ verticalAlign: 'middle', marginRight: 6 }} aria-hidden="true" />
                    {formatDate(info.fechaInicioEvento)} – {formatDate(info.fechaFinEvento)}
                  </dd>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <dt className="text-muted">Vigencia de este enlace</dt>
                  <dd style={{ margin: 0 }}>{formatDateTime(info.expiraEn)}</dd>
                </div>
              </dl>
            </section>

            <section className="card">
              <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 8 }}>
                <Lock size={20} color="var(--color-blue)" aria-hidden="true" />
                <h2>Confirmar participación y crear contraseña</h2>
              </div>
              <p className="text-muted" style={{ marginBottom: 20 }}>
                Al confirmar, se habilitará tu acceso con rol de evaluador para gestionar tus preferencias, disponibilidad y futuras asignaciones.
              </p>

              <form onSubmit={handleConfirmar} noValidate style={{ display: 'grid', gap: 18 }}>
                {errorForm && <Alert variant="danger">{errorForm}</Alert>}

                <div className="field-group">
                  <label htmlFor="pass-nueva" className="field-label">
                    Contraseña segura <span className="field-required">*</span>
                  </label>
                  <input
                    id="pass-nueva"
                    type="password"
                    className="field-input"
                    value={contrasena}
                    onChange={(e) => setContrasena(e.target.value)}
                    autoComplete="new-password"
                    required
                  />
                  <span className="field-help">
                    Mínimo 10 caracteres, al menos una mayúscula, una minúscula, un número y un símbolo (ejemplo: !@#$%).
                  </span>
                </div>

                <div className="field-group">
                  <label htmlFor="pass-conf" className="field-label">
                    Confirmar contraseña <span className="field-required">*</span>
                  </label>
                  <input
                    id="pass-conf"
                    type="password"
                    className="field-input"
                    value={confirmarContrasena}
                    onChange={(e) => setConfirmarContrasena(e.target.value)}
                    autoComplete="new-password"
                    required
                  />
                </div>

                <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12, justifyContent: 'space-between', paddingTop: 8 }}>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => setModalDeclinar(true)}
                    disabled={procesando}
                  >
                    <XCircle size={18} aria-hidden="true" />
                    Declinar participación
                  </button>
                  <button type="submit" className="btn btn-primary" disabled={procesando}>
                    <CheckCircle2 size={18} aria-hidden="true" />
                    {procesando ? 'Activando cuenta...' : 'Confirmar participación'}
                  </button>
                </div>
              </form>
            </section>
          </div>
        )}

        <ConfirmDialog
          open={modalDeclinar}
          title="¿Declinar la invitación como evaluador?"
          description="Si declinas esta invitación, el enlace quedará invalidado y tu solicitud se cerrará sin activar acceso a la plataforma."
          confirmLabel="Declinar invitación"
          variant="danger"
          loading={procesando}
          onConfirm={handleDeclinar}
          onCancel={() => setModalDeclinar(false)}
        >
          <div className="field-group">
            <label htmlFor="motivo-declinar" className="field-label">
              Motivo (opcional)
            </label>
            <textarea
              id="motivo-declinar"
              className="field-textarea"
              placeholder="Indica brevemente si no podrás participar por disponibilidad de agenda..."
              value={motivoDeclinar}
              onChange={(e) => setMotivoDeclinar(e.target.value)}
            />
          </div>
        </ConfirmDialog>
      </div>
    </PublicLayout>
  );
}
