import React, { useEffect, useState } from 'react';
import { CalendarPlus, Check, Save, Trash2 } from 'lucide-react';
import { apiRequest, formatDate } from '../../api/client';
import type { CategoriaDto, DisponibilidadInput, EvaluadorPerfilDto, EventoDto } from '../../types/api';
import { AppShell } from '../../components/layout/AppShell';
import { Alert } from '../../components/feedback/Alert';

export function PreferenciasEvaluadorPage() {
  const [evento, setEvento] = useState<EventoDto | null>(null);
  const [categoriasCatalogo, setCategoriasCatalogo] = useState<CategoriaDto[]>([]);
  const [categoriasIds, setCategoriasIds] = useState<number[]>([]);
  const [disponibilidades, setDisponibilidades] = useState<DisponibilidadInput[]>([]);

  const [cargando, setCargando] = useState(true);
  const [guardando, setGuardando] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [exito, setExito] = useState<string | null>(null);

  useEffect(() => {
    Promise.all([
      apiRequest<EventoDto>('/api/v1/public/evento'),
      apiRequest<CategoriaDto[]>('/api/v1/public/categorias'),
      apiRequest<EvaluadorPerfilDto>('/api/v1/evaluador/perfil'),
    ])
      .then(([evRes, catRes, perfRes]) => {
        setEvento(evRes.datos);
        setCategoriasCatalogo(catRes.datos);
        setCategoriasIds(perfRes.datos.categorias.map((c) => c.idCategoria));
        setDisponibilidades(
          perfRes.datos.disponibilidades.map((d) => ({
            fechaInicio: d.fechaInicio,
            fechaFin: d.fechaFin,
            disponible: d.disponible,
          }))
        );
      })
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  }, []);

  const toggleCategoria = (id: number) => {
    setCategoriasIds((prev) =>
      prev.includes(id) ? prev.filter((c) => c !== id) : [...prev, id]
    );
  };

  const agregarPeriodo = () => {
    if (disponibilidades.length >= 10) return;
    setDisponibilidades((prev) => [
      ...prev,
      { fechaInicio: evento?.fechaInicio || '2026-12-15', fechaFin: evento?.fechaInicio || '2026-12-20', disponible: true },
    ]);
  };

  const actualizarPeriodo = (idx: number, campo: keyof DisponibilidadInput, valor: string | boolean) => {
    setDisponibilidades((prev) =>
      prev.map((item, i) => (i === idx ? { ...item, [campo]: valor } : item))
    );
  };

  const eliminarPeriodo = (idx: number) => {
    if (disponibilidades.length <= 1) return;
    setDisponibilidades((prev) => prev.filter((_, i) => i !== idx));
  };

  const handleGuardar = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setExito(null);

    if (categoriasIds.length === 0) {
      setError('Selecciona al menos una categoría de evaluación.');
      return;
    }
    for (const d of disponibilidades) {
      if (!d.fechaInicio || !d.fechaFin || d.fechaFin < d.fechaInicio) {
        setError('Revisa tus rangos de fechas: la fecha de término no puede ser anterior a la de inicio.');
        return;
      }
    }

    setGuardando(true);
    try {
      const res = await apiRequest<EvaluadorPerfilDto>('/api/v1/evaluador/preferencias', {
        method: 'PUT',
        body: JSON.stringify({ categoriasIds, disponibilidades }),
      });
      setExito(res.mensaje);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'No se pudieron guardar tus preferencias.');
    } finally {
      setGuardando(false);
    }
  };

  return (
    <AppShell area="evaluador">
      <div className="page-header">
        <div>
          <h1>Preferencias y disponibilidad</h1>
          <p className="page-header-desc">
            Actualiza las categorías en las que prefieres evaluar y tus fechas disponibles conforme al calendario oficial del evento.
          </p>
        </div>
      </div>

      {cargando && <div className="card">Cargando tus preferencias actuales...</div>}

      {!cargando && (
        <form onSubmit={handleGuardar} noValidate className="card" style={{ display: 'grid', gap: 24 }}>
          {error && <Alert variant="danger">{error}</Alert>}
          {exito && <Alert variant="success">{exito}</Alert>}

          <div className="field-group">
            <span className="field-label">
              Categorías de evaluación <span className="field-required">*</span>
            </span>
            <div className="selectable-grid">
              {categoriasCatalogo.map((c) => {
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
          </div>

          <div className="field-group">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
              <div>
                <span className="field-label">
                  Periodos de disponibilidad <span className="field-required">*</span>
                </span>
                {evento && (
                  <div className="field-help">
                    Vigencia del evento: {formatDate(evento.fechaInicio)} al {formatDate(evento.fechaFin)}.
                  </div>
                )}
              </div>
              <button type="button" className="btn btn-secondary btn-sm" onClick={agregarPeriodo}>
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
                    background: 'var(--color-surface)',
                    border: '1px solid var(--color-border-subtle)',
                    display: 'grid',
                    gap: 10,
                  }}
                >
                  <div className="form-grid">
                    <div className="field-group">
                      <label htmlFor={`ev-ini-${idx}`} className="field-label">
                        Fecha de inicio <span className="field-required">*</span>
                      </label>
                      <input
                        id={`ev-ini-${idx}`}
                        type="date"
                        className="field-input"
                        min={evento?.fechaInicio}
                        max={evento?.fechaFin}
                        value={d.fechaInicio}
                        onChange={(e) => actualizarPeriodo(idx, 'fechaInicio', e.target.value)}
                      />
                    </div>
                    <div className="field-group">
                      <label htmlFor={`ev-fin-${idx}`} className="field-label">
                        Fecha de término <span className="field-required">*</span>
                      </label>
                      <input
                        id={`ev-fin-${idx}`}
                        type="date"
                        className="field-input"
                        min={d.fechaInicio || evento?.fechaInicio}
                        max={evento?.fechaFin}
                        value={d.fechaFin}
                        onChange={(e) => actualizarPeriodo(idx, 'fechaFin', e.target.value)}
                      />
                    </div>
                  </div>
                  {disponibilidades.length > 1 && (
                    <div style={{ textAlign: 'right' }}>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        style={{ color: 'var(--color-danger)' }}
                        onClick={() => eliminarPeriodo(idx)}
                      >
                        <Trash2 size={15} aria-hidden="true" />
                        Quitar periodo
                      </button>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <button type="submit" className="btn btn-primary" disabled={guardando}>
              <Save size={18} aria-hidden="true" />
              {guardando ? 'Guardando cambios...' : 'Guardar preferencias'}
            </button>
          </div>
        </form>
      )}
    </AppShell>
  );
}
