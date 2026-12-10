import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, CheckCircle2, Copy, XCircle } from 'lucide-react';
import { apiRequest, formatDate, formatDateTime } from '../../api/client';
import type { DictamenResponse, SolicitudDetalleDto } from '../../types/api';
import { AppShell } from '../../components/layout/AppShell';
import { StatusBadge } from '../../components/feedback/StatusBadge';
import { Alert } from '../../components/feedback/Alert';
import { ConfirmDialog } from '../../components/security/ConfirmDialog';

export function DetalleSolicitudPage() {
  const { idSolicitud } = useParams();
  const [detalle, setDetalle] = useState<SolicitudDetalleDto | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [observaciones, setObservaciones] = useState('');
  const [modalTipo, setModalTipo] = useState<'aprobar' | 'rechazar' | null>(null);
  const [procesando, setProcesando] = useState(false);
  const [resultadoDictamen, setResultadoDictamen] = useState<{ mensaje: string; enlaceDev?: string } | null>(null);

  const cargar = () => {
    setCargando(true);
    setError(null);
    apiRequest<SolicitudDetalleDto>(`/api/v1/organizador/solicitudes/${idSolicitud}`)
      .then((res) => setDetalle(res.datos))
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  };

  useEffect(() => {
    cargar();
  }, [idSolicitud]);

  const ejecutarDictamen = async () => {
    if (!modalTipo || !detalle) return;
    if (modalTipo === 'rechazar' && observaciones.trim().length < 10) {
      setError('Indica un motivo de rechazo claro (mínimo 10 caracteres) antes de confirmar.');
      return;
    }

    setProcesando(true);
    setError(null);
    try {
      const endpoint =
        modalTipo === 'aprobar'
          ? `/api/v1/organizador/solicitudes/${detalle.idSolicitud}/aprobar`
          : `/api/v1/organizador/solicitudes/${detalle.idSolicitud}/rechazar`;

      const res = await apiRequest<DictamenResponse>(endpoint, {
        method: 'POST',
        body: JSON.stringify({ observaciones: observaciones.trim() }),
      });

      setResultadoDictamen({
        mensaje: res.mensaje,
        enlaceDev: res.datos.enlaceInvitacionDesarrollo,
      });
      setModalTipo(null);
      setObservaciones('');
      cargar();
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'No se pudo emitir el dictamen.');
      setModalTipo(null);
    } finally {
      setProcesando(false);
    }
  };

  return (
    <AppShell area="organizador">
      <div className="breadcrumbs">
        <Link to="/organizador/solicitudes">Solicitudes</Link>
        <span>/</span>
        <span>{detalle?.folio || `Solicitud #${idSolicitud}`}</span>
      </div>

      <div className="page-header">
        <div>
          <h1>{detalle ? detalle.nombreCompleto : 'Detalle de solicitud'}</h1>
          <p className="page-header-desc">
            Revisión integral del perfil académico, categorías preferidas y disponibilidad declarada.
          </p>
        </div>
        <Link to="/organizador/solicitudes" className="btn btn-secondary">
          <ArrowLeft size={16} aria-hidden="true" />
          Volver al listado
        </Link>
      </div>

      {error && (
        <div style={{ marginBottom: 20 }}>
          <Alert variant="danger">{error}</Alert>
        </div>
      )}

      {resultadoDictamen && (
        <div style={{ marginBottom: 20, display: 'grid', gap: 12 }}>
          <Alert variant="success" title="Dictamen registrado correctamente">
            {resultadoDictamen.mensaje}
          </Alert>
          {resultadoDictamen.enlaceDev && (
            <Alert variant="info" title="Enlace único de confirmación (visible en entorno sin SMTP)">
              <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                <a href={resultadoDictamen.enlaceDev} style={{ wordBreak: 'break-all', fontWeight: 600 }}>
                  {resultadoDictamen.enlaceDev}
                </a>
                <div>
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    onClick={() => navigator.clipboard.writeText(resultadoDictamen.enlaceDev || '')}
                  >
                    <Copy size={14} aria-hidden="true" />
                    Copiar enlace de invitación
                  </button>
                </div>
              </div>
            </Alert>
          )}
        </div>
      )}

      {cargando && <div className="card">Cargando expediente del aspirante...</div>}

      {detalle && (
        <div style={{ display: 'grid', gap: 22 }}>
          <section className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12, marginBottom: 18 }}>
              <div>
                <span className="text-muted">Folio de seguimiento: </span>
                <strong style={{ fontFamily: 'monospace', fontSize: '1rem' }}>{detalle.folio}</strong>
              </div>
              <StatusBadge estado={detalle.estado} />
            </div>

            <div className="form-grid" style={{ gap: 16 }}>
              <div>
                <div className="text-muted">Correo institucional</div>
                <div style={{ fontWeight: 600 }}>{detalle.correo}</div>
              </div>
              <div>
                <div className="text-muted">Teléfono</div>
                <div style={{ fontWeight: 600 }}>{detalle.telefono}</div>
              </div>
              <div>
                <div className="text-muted">Institución de procedencia</div>
                <div style={{ fontWeight: 600 }}>{detalle.institucion}</div>
              </div>
              <div>
                <div className="text-muted">Grado académico</div>
                <div style={{ fontWeight: 600 }}>{detalle.gradoAcademico}</div>
              </div>
              <div>
                <div className="text-muted">Áreas de formación</div>
                <div style={{ fontWeight: 600 }}>{detalle.areasFormacion.join(', ')}</div>
              </div>
              <div>
                <div className="text-muted">Línea de investigación</div>
                <div style={{ fontWeight: 600 }}>{detalle.lineaInvestigacion}</div>
              </div>
              <div className="form-grid-full">
                <div className="text-muted" style={{ marginBottom: 4 }}>Perfil y experiencia académica</div>
                <div style={{ background: 'var(--color-surface)', padding: 14, borderRadius: 8 }}>
                  {detalle.perfilAcademico}
                </div>
              </div>
            </div>
          </section>

          <div className="form-grid">
            <section className="card">
              <h2 style={{ marginBottom: 12 }}>Categorías solicitadas</h2>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                {detalle.categorias.map((c) => (
                  <span key={c.idCategoria} className="status-badge status-info">
                    {c.nombre}
                  </span>
                ))}
              </div>
            </section>

            <section className="card">
              <h2 style={{ marginBottom: 12 }}>Disponibilidad declarada</h2>
              <ul style={{ margin: 0, paddingLeft: 18, display: 'grid', gap: 6 }}>
                {detalle.disponibilidades.map((d) => (
                  <li key={d.idDisponibilidad}>
                    {formatDate(d.fechaInicio)} al {formatDate(d.fechaFin)}
                  </li>
                ))}
              </ul>
            </section>
          </div>

          {detalle.observaciones && (
            <section className="card">
              <h2 style={{ marginBottom: 8 }}>Dictamen y observaciones registradas</h2>
              <p>{detalle.observaciones}</p>
              <div className="text-muted" style={{ marginTop: 6 }}>
                Fecha de dictamen: {formatDateTime(detalle.fechaRespuesta)}
              </div>
            </section>
          )}

          {detalle.estado === 'PENDIENTE' && (
            <section className="card" style={{ borderLeft: '4px solid var(--color-blue)' }}>
              <h2 style={{ marginBottom: 6 }}>Emitir dictamen del organizador</h2>
              <p className="text-muted" style={{ marginBottom: 16 }}>
                Aprobar la solicitud enviará un enlace único de confirmación al aspirante. Los permisos de evaluador solo se habilitarán cuando confirme y cree su contraseña.
              </p>

              <div className="field-group" style={{ marginBottom: 18 }}>
                <label htmlFor="obs-dictamen" className="field-label">
                  Observaciones o motivo del dictamen (obligatorio al rechazar)
                </label>
                <textarea
                  id="obs-dictamen"
                  className="field-textarea"
                  placeholder="Ejemplo: Cumple con el perfil académico requerido en el área de TI..."
                  value={observaciones}
                  onChange={(e) => setObservaciones(e.target.value)}
                />
              </div>

              <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
                <button
                  type="button"
                  className="btn btn-success"
                  onClick={() => setModalTipo('aprobar')}
                >
                  <CheckCircle2 size={18} aria-hidden="true" />
                  Aprobar solicitud
                </button>
                <button
                  type="button"
                  className="btn btn-danger"
                  onClick={() => setModalTipo('rechazar')}
                >
                  <XCircle size={18} aria-hidden="true" />
                  Rechazar solicitud
                </button>
              </div>
            </section>
          )}
        </div>
      )}

      <ConfirmDialog
        open={modalTipo !== null}
        title={modalTipo === 'aprobar' ? '¿Aprobar solicitud de evaluador?' : '¿Rechazar solicitud de evaluador?'}
        description={
          modalTipo === 'aprobar'
            ? 'Se notificará al aspirante con un enlace seguro de confirmación de un solo uso y quedará registrado en la bitácora de auditoría.'
            : 'Esta acción notificará el rechazo al aspirante y cerrará la solicitud. La operación quedará registrada en la bitácora de auditoría.'
        }
        confirmLabel={modalTipo === 'aprobar' ? 'Confirmar aprobación' : 'Confirmar rechazo'}
        variant={modalTipo === 'aprobar' ? 'success' : 'danger'}
        loading={procesando}
        onConfirm={ejecutarDictamen}
        onCancel={() => setModalTipo(null)}
      />
    </AppShell>
  );
}
