import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowLeft,
  ArrowRight,
  CalendarPlus,
  Check,
  CheckCircle2,
  Lock,
  RefreshCw,
  Send,
  ShieldCheck,
  Trash2,
} from 'lucide-react';
import { ApiClientError, apiRequest, formatDate, formatDateTime } from '../../api/client';
import type {
  AreaDto,
  CaptchaChallenge,
  CategoriaDto,
  DisponibilidadInput,
  EventoDto,
  RegistroSolicitudResponse,
} from '../../types/api';
import { PublicLayout } from '../../components/layout/PublicLayout';
import { Alert } from '../../components/feedback/Alert';

export function RegistroEvaluadorPage() {
  const [paso, setPaso] = useState<1 | 2 | 3>(1);
  const [evento, setEvento] = useState<EventoDto | null>(null);
  const [categorias, setCategorias] = useState<CategoriaDto[]>([]);
  const [areas, setAreas] = useState<AreaDto[]>([]);
  const [captcha, setCaptcha] = useState<CaptchaChallenge | null>(null);
  const [cargandoCatalogos, setCargandoCatalogos] = useState(true);

  // Paso 1: Datos personales y perfil académico
  const [nombre, setNombre] = useState('');
  const [apellidos, setApellidos] = useState('');
  const [correo, setCorreo] = useState('');
  const [telefono, setTelefono] = useState('');
  const [institucion, setInstitucion] = useState('');
  const [gradoAcademico, setGradoAcademico] = useState('');
  const [areasSeleccionadas, setAreasSeleccionadas] = useState<string[]>([]);
  const [lineaInvestigacion, setLineaInvestigacion] = useState('');
  const [perfilAcademico, setPerfilAcademico] = useState('');

  // Paso 2: Categorías y disponibilidad
  const [categoriasIds, setCategoriasIds] = useState<number[]>([]);
  const [disponibilidades, setDisponibilidades] = useState<DisponibilidadInput[]>([
    { fechaInicio: '2026-12-15', fechaFin: '2026-12-20', disponible: true },
  ]);

  // Paso 3: Consentimiento y verificación
  const [aceptoPrivacidad, setAceptoPrivacidad] = useState(false);
  const [captchaRespuesta, setCaptchaRespuesta] = useState('');

  const [errores, setErrores] = useState<Record<string, string>>({});
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);
  const [confirmacion, setConfirmacion] = useState<RegistroSolicitudResponse | null>(null);

  const cargarCaptcha = async () => {
    try {
      const res = await apiRequest<CaptchaChallenge>('/api/v1/public/captcha');
      setCaptcha(res.datos);
      setCaptchaRespuesta('');
    } catch {
      setErrorGeneral('No se pudo generar la verificación de seguridad. Intenta recargar.');
    }
  };

  useEffect(() => {
    Promise.all([
      apiRequest<EventoDto>('/api/v1/public/evento'),
      apiRequest<CategoriaDto[]>('/api/v1/public/categorias'),
      apiRequest<AreaDto[]>('/api/v1/public/areas'),
      apiRequest<CaptchaChallenge>('/api/v1/public/captcha'),
    ])
      .then(([evRes, catRes, areaRes, capRes]) => {
        setEvento(evRes.datos);
        setCategorias(catRes.datos);
        setAreas(areaRes.datos);
        setCaptcha(capRes.datos);
      })
      .catch((err) => setErrorGeneral(err.message))
      .finally(() => setCargandoCatalogos(false));
  }, []);

  const toggleArea = (codigo: string) => {
    setAreasSeleccionadas((prev) =>
      prev.includes(codigo) ? prev.filter((c) => c !== codigo) : [...prev, codigo]
    );
  };

  const toggleCategoria = (id: number) => {
    setCategoriasIds((prev) =>
      prev.includes(id) ? prev.filter((c) => c !== id) : [...prev, id]
    );
  };

  const agregarDisponibilidad = () => {
    if (disponibilidades.length >= 10) return;
    setDisponibilidades((prev) => [
      ...prev,
      { fechaInicio: evento?.fechaInicio || '2026-12-15', fechaFin: evento?.fechaInicio || '2026-12-20', disponible: true },
    ]);
  };

  const actualizarDisponibilidad = (index: number, campo: keyof DisponibilidadInput, valor: string | boolean) => {
    setDisponibilidades((prev) =>
      prev.map((item, idx) => (idx === index ? { ...item, [campo]: valor } : item))
    );
  };

  const eliminarDisponibilidad = (index: number) => {
    if (disponibilidades.length <= 1) return;
    setDisponibilidades((prev) => prev.filter((_, idx) => idx !== index));
  };

  const validarPaso1 = (): boolean => {
    const err: Record<string, string> = {};
    if (nombre.trim().length < 2) err.nombre = 'Completa este campo para continuar.';
    if (apellidos.trim().length < 2) err.apellidos = 'Completa este campo para continuar.';
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo.trim())) {
      err.correo = 'Revisa el formato del correo institucional e inténtalo nuevamente.';
    }
    if (!/^[0-9+()\-\s]{8,20}$/.test(telefono.trim())) {
      err.telefono = 'Ingresa un teléfono de contacto válido (8 a 20 caracteres).';
    }
    if (institucion.trim().length < 3) err.institucion = 'Completa este campo para continuar.';
    if (gradoAcademico.trim().length < 3) err.gradoAcademico = 'Completa este campo para continuar.';
    if (areasSeleccionadas.length === 0) err.areasFormacion = 'Selecciona al menos un área de formación.';
    if (lineaInvestigacion.trim().length < 5) {
      err.lineaInvestigacion = 'Describe tu línea de investigación (mínimo 5 caracteres).';
    }
    if (perfilAcademico.trim().length < 30) {
      err.perfilAcademico = 'Describe tu experiencia y perfil académico (mínimo 30 caracteres).';
    }
    setErrores(err);
    return Object.keys(err).length === 0;
  };

  const validarPaso2 = (): boolean => {
    const err: Record<string, string> = {};
    if (categoriasIds.length === 0) {
      err.categoriasIds = 'Selecciona al menos una categoría de evaluación.';
    }
    disponibilidades.forEach((d, idx) => {
      if (!d.fechaInicio || !d.fechaFin) {
        err[`disp_${idx}`] = 'Completa las fechas de inicio y término.';
      } else if (d.fechaFin < d.fechaInicio) {
        err[`disp_${idx}`] = 'La fecha de término no puede ser anterior a la fecha de inicio.';
      } else if (evento && (d.fechaInicio < evento.fechaInicio || d.fechaFin > evento.fechaFin)) {
        err[`disp_${idx}`] = `Las fechas deben estar dentro del evento (${formatDate(evento.fechaInicio)} al ${formatDate(evento.fechaFin)}).`;
      }
    });
    setErrores(err);
    return Object.keys(err).length === 0;
  };

  const irPasoSiguiente = () => {
    setErrorGeneral(null);
    if (paso === 1 && validarPaso1()) setPaso(2);
    else if (paso === 2 && validarPaso2()) setPaso(3);
  };

  const handleEnviar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorGeneral(null);
    const err: Record<string, string> = {};
    if (!aceptoPrivacidad) {
      err.aceptoPrivacidad = 'Debes aceptar el aviso de privacidad para enviar tu solicitud.';
    }
    if (!captchaRespuesta.trim() || !captcha) {
      err.captchaRespuesta = 'Completa la verificación de seguridad.';
    }
    setErrores(err);
    if (Object.keys(err).length > 0) return;

    setEnviando(true);
    try {
      const res = await apiRequest<RegistroSolicitudResponse>('/api/v1/public/evaluadores/solicitudes', {
        method: 'POST',
        body: JSON.stringify({
          nombre: nombre.trim(),
          apellidos: apellidos.trim(),
          correo: correo.trim(),
          telefono: telefono.trim(),
          institucion: institucion.trim(),
          gradoAcademico: gradoAcademico.trim(),
          areasFormacion: areasSeleccionadas,
          lineaInvestigacion: lineaInvestigacion.trim(),
          perfilAcademico: perfilAcademico.trim(),
          categoriasIds,
          disponibilidades,
          aceptoAvisoPrivacidad: aceptoPrivacidad,
          captchaToken: captcha!.token,
          captchaRespuesta: captchaRespuesta.trim(),
        }),
      });
      setConfirmacion(res.datos);
    } catch (ex: unknown) {
      if (ex instanceof ApiClientError) {
        setErrorGeneral(ex.message);
        if (ex.erroresCampos) setErrores(ex.erroresCampos);
      } else {
        setErrorGeneral('No se pudo completar la operación. Inténtalo nuevamente; tus datos no se han enviado.');
      }
      void cargarCaptcha();
    } finally {
      setEnviando(false);
    }
  };

  if (confirmacion) {
    return (
      <PublicLayout>
        <div style={{ maxWidth: 680, margin: '0 auto' }}>
          <section className="card" style={{ padding: 32 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 16 }}>
              <div
                style={{
                  width: 48,
                  height: 48,
                  borderRadius: '50%',
                  background: 'var(--color-teal-soft)',
                  color: 'var(--color-teal)',
                  display: 'inline-flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                }}
              >
                <CheckCircle2 size={28} aria-hidden="true" />
              </div>
              <div>
                <h1 style={{ fontSize: '1.55rem' }}>Solicitud registrada correctamente</h1>
                <p className="text-muted">Conserva tu folio para consultar el avance de tu dictamen.</p>
              </div>
            </div>

            <Alert variant="success" title="Siguiente paso">
              {confirmacion.siguientePaso}
            </Alert>

            <div
              style={{
                background: 'var(--color-surface)',
                borderRadius: 10,
                padding: 18,
                margin: '20px 0',
                display: 'grid',
                gap: 8,
              }}
            >
              <div><strong>Folio de seguimiento:</strong> <span style={{ fontFamily: 'monospace', fontSize: '1.05rem', color: 'var(--color-navy)' }}>{confirmacion.folio}</span></div>
              <div><strong>Estado actual:</strong> Pendiente / En revisión (sin privilegios de evaluador hasta autorización)</div>
              <div><strong>Fecha y hora de registro:</strong> {formatDateTime(confirmacion.fechaSolicitud)}</div>
            </div>

            <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
              <Link to="/estado-solicitud" className="btn btn-primary">
                Consultar estado de solicitud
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

  return (
    <PublicLayout>
      <div style={{ maxWidth: 880, margin: '0 auto' }}>
        <div className="page-header">
          <div>
            <h1>Registro público de aspirante a evaluador</h1>
            <p className="page-header-desc">
              Completa tus datos personales, perfil académico, categorías y disponibilidad. Los campos marcados con <span style={{ color: 'var(--color-danger)', fontWeight: 700 }}>*</span> son obligatorios.
            </p>
          </div>
        </div>

        {cargandoCatalogos && <div className="card">Cargando formulario y catálogos del evento...</div>}

        {!cargandoCatalogos && evento && !evento.registroAbierto && (
          <div className="card" style={{ display: 'grid', gap: 16 }}>
            <Alert variant="warning" title="Registro fuera de periodo">
              El periodo de registro ha finalizado. Ya no es posible enviar nuevos registros.
            </Alert>
            <div>
              <Link to="/" className="btn btn-secondary">
                <Lock size={16} aria-hidden="true" />
                Volver a la convocatoria
              </Link>
            </div>
          </div>
        )}

        {!cargandoCatalogos && (!evento || evento.registroAbierto) && (
          <>
            {/* Indicador de pasos (Manual §9.1) */}
            <nav aria-label="Progreso del formulario" className="stepper">
              {[
                { num: 1, title: 'Paso 1 de 3', sub: 'Datos personales y perfil académico' },
                { num: 2, title: 'Paso 2 de 3', sub: 'Categorías y disponibilidad' },
                { num: 3, title: 'Paso 3 de 3', sub: 'Revisión y envío' },
              ].map((st) => (
                <div
                  key={st.num}
                  className={`step-item ${paso === st.num ? 'is-current' : paso > st.num ? 'is-done' : ''}`}
                  aria-current={paso === st.num ? 'step' : undefined}
                >
                  <span className="step-num" aria-hidden="true">
                    {paso > st.num ? <Check size={16} /> : st.num}
                  </span>
                  <div>
                    <div style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--color-navy)' }}>{st.title}</div>
                    <div className="text-muted">{st.sub}</div>
                  </div>
                </div>
              ))}
            </nav>

            {errorGeneral && (
              <div style={{ marginBottom: 20 }}>
                <Alert variant="danger" title="No se pudo completar el registro">
                  {errorGeneral}
                </Alert>
              </div>
            )}

            <form onSubmit={handleEnviar} noValidate className="card">
              {/* PASO 1 */}
              {paso === 1 && (
                <div style={{ display: 'grid', gap: 22 }}>
                  <div>
                    <h2>Datos personales y perfil académico</h2>
                    <p className="text-muted">
                      Esta información permitirá al comité organizador evaluar tu idoneidad y prevenir conflictos institucionales en la asignación de proyectos.
                    </p>
                  </div>

                  <div className="form-grid">
                    <div className="field-group">
                      <label htmlFor="reg-nombre" className="field-label">
                        Nombre(s) <span className="field-required">*</span>
                      </label>
                      <input
                        id="reg-nombre"
                        className={`field-input ${errores.nombre ? 'is-invalid' : ''}`}
                        value={nombre}
                        onChange={(e) => setNombre(e.target.value)}
                        aria-invalid={!!errores.nombre}
                      />
                      {errores.nombre && <span className="field-error" role="alert">{errores.nombre}</span>}
                    </div>

                    <div className="field-group">
                      <label htmlFor="reg-apellidos" className="field-label">
                        Apellidos <span className="field-required">*</span>
                      </label>
                      <input
                        id="reg-apellidos"
                        className={`field-input ${errores.apellidos ? 'is-invalid' : ''}`}
                        value={apellidos}
                        onChange={(e) => setApellidos(e.target.value)}
                        aria-invalid={!!errores.apellidos}
                      />
                      {errores.apellidos && <span className="field-error" role="alert">{errores.apellidos}</span>}
                    </div>

                    <div className="field-group">
                      <label htmlFor="reg-correo" className="field-label">
                        Correo institucional <span className="field-required">*</span>
                      </label>
                      <input
                        id="reg-correo"
                        type="email"
                        placeholder="nombre.apellido@institucion.edu.mx"
                        className={`field-input ${errores.correo ? 'is-invalid' : ''}`}
                        value={correo}
                        onChange={(e) => setCorreo(e.target.value)}
                        aria-invalid={!!errores.correo}
                      />
                      <span className="field-help">Recibirás aquí la notificación del dictamen y, en su caso, el enlace de confirmación.</span>
                      {errores.correo && <span className="field-error" role="alert">{errores.correo}</span>}
                    </div>

                    <div className="field-group">
                      <label htmlFor="reg-telefono" className="field-label">
                        Teléfono de contacto <span className="field-required">*</span>
                      </label>
                      <input
                        id="reg-telefono"
                        type="tel"
                        placeholder="228 812 3456"
                        className={`field-input ${errores.telefono ? 'is-invalid' : ''}`}
                        value={telefono}
                        onChange={(e) => setTelefono(e.target.value)}
                        aria-invalid={!!errores.telefono}
                      />
                      {errores.telefono && <span className="field-error" role="alert">{errores.telefono}</span>}
                    </div>

                    <div className="field-group">
                      <label htmlFor="reg-institucion" className="field-label">
                        Institución de procedencia <span className="field-required">*</span>
                      </label>
                      <input
                        id="reg-institucion"
                        placeholder="Ejemplo: Universidad Veracruzana"
                        className={`field-input ${errores.institucion ? 'is-invalid' : ''}`}
                        value={institucion}
                        onChange={(e) => setInstitucion(e.target.value)}
                        aria-invalid={!!errores.institucion}
                      />
                      {errores.institucion && <span className="field-error" role="alert">{errores.institucion}</span>}
                    </div>

                    <div className="field-group">
                      <label htmlFor="reg-grado" className="field-label">
                        Grado académico <span className="field-required">*</span>
                      </label>
                      <input
                        id="reg-grado"
                        placeholder="Ejemplo: Doctorado en Ciencias de la Computación"
                        className={`field-input ${errores.gradoAcademico ? 'is-invalid' : ''}`}
                        value={gradoAcademico}
                        onChange={(e) => setGradoAcademico(e.target.value)}
                        aria-invalid={!!errores.gradoAcademico}
                      />
                      {errores.gradoAcademico && <span className="field-error" role="alert">{errores.gradoAcademico}</span>}
                    </div>

                    <div className="field-group form-grid-full">
                      <span className="field-label">
                        Áreas de formación científica <span className="field-required">*</span>
                      </span>
                      <div className="selectable-grid">
                        {areas.map((a) => {
                          const activa = areasSeleccionadas.includes(a.codigo);
                          return (
                            <button
                              key={a.codigo}
                              type="button"
                              className={`selectable-option ${activa ? 'is-active' : ''}`}
                              aria-pressed={activa}
                              onClick={() => toggleArea(a.codigo)}
                            >
                              <span
                                style={{
                                  width: 22,
                                  height: 22,
                                  borderRadius: 6,
                                  border: `1.5px solid ${activa ? 'var(--color-teal)' : 'var(--color-border)'}`,
                                  background: activa ? 'var(--color-teal)' : 'var(--color-white)',
                                  color: 'var(--color-white)',
                                  display: 'inline-flex',
                                  alignItems: 'center',
                                  justifyContent: 'center',
                                  flexShrink: 0,
                                  marginTop: 1,
                                }}
                                aria-hidden="true"
                              >
                                {activa && <Check size={14} />}
                              </span>
                              <span>
                                <strong style={{ display: 'block', fontSize: '0.88rem' }}>{a.codigo}</strong>
                                <span className="text-muted">{a.nombre}</span>
                              </span>
                            </button>
                          );
                        })}
                      </div>
                      {errores.areasFormacion && <span className="field-error" role="alert">{errores.areasFormacion}</span>}
                    </div>

                    <div className="field-group form-grid-full">
                      <label htmlFor="reg-linea" className="field-label">
                        Línea de investigación principal <span className="field-required">*</span>
                      </label>
                      <input
                        id="reg-linea"
                        placeholder="Ejemplo: Inteligencia artificial aplicada a salud pública"
                        className={`field-input ${errores.lineaInvestigacion ? 'is-invalid' : ''}`}
                        value={lineaInvestigacion}
                        onChange={(e) => setLineaInvestigacion(e.target.value)}
                        aria-invalid={!!errores.lineaInvestigacion}
                      />
                      {errores.lineaInvestigacion && <span className="field-error" role="alert">{errores.lineaInvestigacion}</span>}
                    </div>

                    <div className="field-group form-grid-full">
                      <label htmlFor="reg-perfil" className="field-label">
                        Semblanza y experiencia académica <span className="field-required">*</span>
                      </label>
                      <textarea
                        id="reg-perfil"
                        className={`field-textarea ${errores.perfilAcademico ? 'is-invalid' : ''}`}
                        placeholder="Describe brevemente tu trayectoria docente, publicaciones o participación previa como evaluador..."
                        value={perfilAcademico}
                        onChange={(e) => setPerfilAcademico(e.target.value)}
                        aria-invalid={!!errores.perfilAcademico}
                      />
                      <span className="field-help">Mínimo 30 caracteres ({perfilAcademico.trim().length} capturados).</span>
                      {errores.perfilAcademico && <span className="field-error" role="alert">{errores.perfilAcademico}</span>}
                    </div>
                  </div>

                  <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 12 }}>
                    <Link to="/" className="btn btn-secondary">
                      Cancelar
                    </Link>
                    <button type="button" className="btn btn-primary" onClick={irPasoSiguiente}>
                      Continuar a preferencias
                      <ArrowRight size={18} aria-hidden="true" />
                    </button>
                  </div>
                </div>
              )}

              {/* PASO 2 */}
              {paso === 2 && (
                <div style={{ display: 'grid', gap: 22 }}>
                  <div>
                    <h2>Preferencias de categorías y disponibilidad</h2>
                    <p className="text-muted">
                      Selecciona las categorías del catálogo oficial en las que deseas evaluar y tus periodos de disponibilidad dentro del evento.
                    </p>
                  </div>

                  <div className="field-group">
                    <span className="field-label">
                      Categorías que prefieres evaluar <span className="field-required">*</span>
                    </span>
                    <div className="selectable-grid">
                      {categorias.map((c) => {
                        const activa = categoriasIds.includes(c.idCategoria);
                        return (
                          <button
                            key={c.idCategoria}
                            type="button"
                            className={`selectable-option ${activa ? 'is-active' : ''}`}
                            aria-pressed={activa}
                            onClick={() => toggleCategoria(c.idCategoria)}
                          >
                            <span
                              style={{
                                width: 22,
                                height: 22,
                                borderRadius: 6,
                                border: `1.5px solid ${activa ? 'var(--color-teal)' : 'var(--color-border)'}`,
                                background: activa ? 'var(--color-teal)' : 'var(--color-white)',
                                color: 'var(--color-white)',
                                display: 'inline-flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                                flexShrink: 0,
                              }}
                              aria-hidden="true"
                            >
                              {activa && <Check size={14} />}
                            </span>
                            <span>
                              <strong style={{ display: 'block', fontSize: '0.92rem' }}>{c.nombre}</strong>
                              <span className="text-muted">{c.descripcion}</span>
                            </span>
                          </button>
                        );
                      })}
                    </div>
                    {errores.categoriasIds && <span className="field-error" role="alert">{errores.categoriasIds}</span>}
                  </div>

                  <div className="field-group">
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8 }}>
                      <div>
                        <span className="field-label">
                          Periodos de disponibilidad <span className="field-required">*</span>
                        </span>
                        {evento && (
                          <div className="field-help">
                            Rango permitido del evento: {formatDate(evento.fechaInicio)} al {formatDate(evento.fechaFin)}.
                          </div>
                        )}
                      </div>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={agregarDisponibilidad}
                        disabled={disponibilidades.length >= 10}
                      >
                        <CalendarPlus size={16} aria-hidden="true" />
                        Agregar periodo
                      </button>
                    </div>

                    <div style={{ display: 'grid', gap: 12, marginTop: 8 }}>
                      {disponibilidades.map((d, idx) => (
                        <div
                          key={idx}
                          style={{
                            padding: 14,
                            borderRadius: 10,
                            border: '1px solid var(--color-border-subtle)',
                            background: 'var(--color-surface)',
                            display: 'grid',
                            gap: 10,
                          }}
                        >
                          <div className="form-grid" style={{ alignItems: 'end' }}>
                            <div className="field-group">
                              <label htmlFor={`disp-ini-${idx}`} className="field-label">
                                Fecha de inicio <span className="field-required">*</span>
                              </label>
                              <input
                                id={`disp-ini-${idx}`}
                                type="date"
                                className="field-input"
                                min={evento?.fechaInicio}
                                max={evento?.fechaFin}
                                value={d.fechaInicio}
                                onChange={(e) => actualizarDisponibilidad(idx, 'fechaInicio', e.target.value)}
                              />
                            </div>
                            <div className="field-group">
                              <label htmlFor={`disp-fin-${idx}`} className="field-label">
                                Fecha de término <span className="field-required">*</span>
                              </label>
                              <input
                                id={`disp-fin-${idx}`}
                                type="date"
                                className="field-input"
                                min={d.fechaInicio || evento?.fechaInicio}
                                max={evento?.fechaFin}
                                value={d.fechaFin}
                                onChange={(e) => actualizarDisponibilidad(idx, 'fechaFin', e.target.value)}
                              />
                            </div>
                          </div>
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                            <span className="text-muted">Periodo #{idx + 1} disponible para evaluación</span>
                            {disponibilidades.length > 1 && (
                              <button
                                type="button"
                                className="btn btn-ghost btn-sm"
                                style={{ color: 'var(--color-danger)' }}
                                onClick={() => eliminarDisponibilidad(idx)}
                              >
                                <Trash2 size={15} aria-hidden="true" />
                                Quitar periodo
                              </button>
                            )}
                          </div>
                          {errores[`disp_${idx}`] && (
                            <span className="field-error" role="alert">{errores[`disp_${idx}`]}</span>
                          )}
                        </div>
                      ))}
                    </div>
                  </div>

                  <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, flexWrap: 'wrap' }}>
                    <button type="button" className="btn btn-secondary" onClick={() => setPaso(1)}>
                      <ArrowLeft size={18} aria-hidden="true" />
                      Volver al paso anterior
                    </button>
                    <button type="button" className="btn btn-primary" onClick={irPasoSiguiente}>
                      Revisar solicitud
                      <ArrowRight size={18} aria-hidden="true" />
                    </button>
                  </div>
                </div>
              )}

              {/* PASO 3: REVISIÓN Y ENVÍO */}
              {paso === 3 && (
                <div style={{ display: 'grid', gap: 22 }}>
                  <div>
                    <h2>Revisión y envío de solicitud</h2>
                    <p className="text-muted">
                      Verifica tus datos antes de enviar. Al concluir, tu solicitud quedará pendiente de autorización por el organizador.
                    </p>
                  </div>

                  <div
                    style={{
                      background: 'var(--color-surface)',
                      borderRadius: 10,
                      padding: 18,
                      display: 'grid',
                      gap: 10,
                      fontSize: '0.92rem',
                    }}
                  >
                    <div><strong>Nombre completo:</strong> {nombre} {apellidos}</div>
                    <div><strong>Correo institucional:</strong> {correo}</div>
                    <div><strong>Teléfono:</strong> {telefono}</div>
                    <div><strong>Institución:</strong> {institucion}</div>
                    <div><strong>Grado académico:</strong> {gradoAcademico}</div>
                    <div><strong>Áreas científicas:</strong> {areasSeleccionadas.join(', ')}</div>
                    <div><strong>Línea de investigación:</strong> {lineaInvestigacion}</div>
                    <div>
                      <strong>Categorías elegidas:</strong>{' '}
                      {categorias
                        .filter((c) => categoriasIds.includes(c.idCategoria))
                        .map((c) => c.nombre)
                        .join(', ')}
                    </div>
                    <div>
                      <strong>Disponibilidad:</strong>{' '}
                      {disponibilidades.map((d) => `${formatDate(d.fechaInicio)} al ${formatDate(d.fechaFin)}`).join(' · ')}
                    </div>
                  </div>

                  <Alert variant="info" title="Aviso de privacidad y seguridad">
                    Los datos personales y académicos se utilizarán únicamente para evaluar tu solicitud, gestionar tu participación y evitar conflictos de interés institucional. El registro no otorga permisos de evaluación hasta la aprobación y confirmación oficial.
                  </Alert>

                  <div className="field-group">
                    <label style={{ display: 'flex', alignItems: 'flex-start', gap: 10, cursor: 'pointer' }}>
                      <input
                        type="checkbox"
                        checked={aceptoPrivacidad}
                        onChange={(e) => setAceptoPrivacidad(e.target.checked)}
                        style={{ width: 18, height: 18, marginTop: 2 }}
                      />
                      <span style={{ fontSize: '0.92rem' }}>
                        He leído y acepto el aviso de privacidad y el tratamiento seguro de mis datos para este evento científico. <span className="field-required">*</span>
                      </span>
                    </label>
                    {errores.aceptoPrivacidad && <span className="field-error" role="alert">{errores.aceptoPrivacidad}</span>}
                  </div>

                  {/* CAPTCHA antiautomatización (RNF-SEG-08) */}
                  <div
                    style={{
                      border: '1px solid var(--color-border)',
                      borderRadius: 10,
                      padding: 16,
                      background: '#f8fafc',
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 10, gap: 8 }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontWeight: 600, color: 'var(--color-navy)' }}>
                        <ShieldCheck size={18} color="var(--color-teal)" aria-hidden="true" />
                        Verificación de seguridad
                      </div>
                      <button type="button" className="btn btn-ghost btn-sm" onClick={cargarCaptcha}>
                        <RefreshCw size={15} aria-hidden="true" />
                        Cambiar pregunta
                      </button>
                    </div>
                    <div className="field-group">
                      <label htmlFor="captcha-input" className="field-label">
                        {captcha?.pregunta || 'Cargando verificación...'} <span className="field-required">*</span>
                      </label>
                      <input
                        id="captcha-input"
                        type="text"
                        inputMode="numeric"
                        placeholder="Escribe el resultado numérico"
                        className={`field-input ${errores.captchaRespuesta ? 'is-invalid' : ''}`}
                        style={{ maxWidth: 260 }}
                        value={captchaRespuesta}
                        onChange={(e) => setCaptchaRespuesta(e.target.value)}
                      />
                      {errores.captchaRespuesta && <span className="field-error" role="alert">{errores.captchaRespuesta}</span>}
                    </div>
                  </div>

                  <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, flexWrap: 'wrap' }}>
                    <button type="button" className="btn btn-secondary" onClick={() => setPaso(2)} disabled={enviando}>
                      <ArrowLeft size={18} aria-hidden="true" />
                      Modificar datos
                    </button>
                    <button type="submit" className="btn btn-primary" disabled={enviando}>
                      <Send size={18} aria-hidden="true" />
                      {enviando ? 'Enviando solicitud...' : 'Enviar solicitud'}
                    </button>
                  </div>
                </div>
              )}
            </form>
          </>
        )}
      </div>
    </PublicLayout>
  );
}
