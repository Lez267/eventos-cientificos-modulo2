import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Eye, Search } from 'lucide-react';
import { apiRequest, formatDateTime } from '../../api/client';
import type { CategoriaDto, PaginaSolicitudesDto } from '../../types/api';
import { AppShell } from '../../components/layout/AppShell';
import { StatusBadge } from '../../components/feedback/StatusBadge';
import { Alert } from '../../components/feedback/Alert';

export function SolicitudesEvaluadorPage() {
  const [estado, setEstado] = useState('');
  const [categoriaId, setCategoriaId] = useState('');
  const [busqueda, setBusqueda] = useState('');
  const [pagina, setPagina] = useState(0);

  const [categorias, setCategorias] = useState<CategoriaDto[]>([]);
  const [resultado, setResultado] = useState<PaginaSolicitudesDto | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    apiRequest<CategoriaDto[]>('/api/v1/public/categorias')
      .then((res) => setCategorias(res.datos))
      .catch(() => {});
  }, []);

  useEffect(() => {
    setCargando(true);
    setError(null);
    const params = new URLSearchParams();
    params.set('pagina', String(pagina));
    params.set('tamano', '10');
    if (estado) params.set('estado', estado);
    if (busqueda.trim()) params.set('busqueda', busqueda.trim());
    if (categoriaId) params.set('categoriaId', categoriaId);

    apiRequest<PaginaSolicitudesDto>(`/api/v1/organizador/solicitudes?${params.toString()}`)
      .then((res) => setResultado(res.datos))
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false));
  }, [estado, categoriaId, busqueda, pagina]);

  return (
    <AppShell area="organizador">
      <div className="page-header">
        <div>
          <h1>Solicitudes de evaluadores</h1>
          <p className="page-header-desc">
            Revisa los perfiles académicos enviados públicamente y emite el dictamen de aprobación o rechazo.
          </p>
        </div>
      </div>

      {/* Filtros agrupados y con etiquetas (Manual §4.3) */}
      <section className="card card-compact" style={{ marginBottom: 20 }}>
        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
            gap: 14,
            alignItems: 'end',
          }}
        >
          <div className="field-group">
            <label htmlFor="filtro-busqueda" className="field-label">
              Buscar aspirante, correo, institución o folio
            </label>
            <div style={{ position: 'relative' }}>
              <input
                id="filtro-busqueda"
                type="search"
                className="field-input"
                placeholder="Nombre, folio o institución..."
                value={busqueda}
                onChange={(e) => {
                  setBusqueda(e.target.value);
                  setPagina(0);
                }}
              />
            </div>
          </div>

          <div className="field-group">
            <label htmlFor="filtro-estado" className="field-label">
              Estado de solicitud
            </label>
            <select
              id="filtro-estado"
              className="field-select"
              value={estado}
              onChange={(e) => {
                setEstado(e.target.value);
                setPagina(0);
              }}
            >
              <option value="">Todos los estados</option>
              <option value="PENDIENTE">Pendiente / En revisión</option>
              <option value="APROBADA">Aprobada (pendiente confirmar)</option>
              <option value="CONFIRMADA">Confirmada / Activa</option>
              <option value="RECHAZADA">Rechazada</option>
              <option value="DECLINADA">Declinada</option>
            </select>
          </div>

          <div className="field-group">
            <label htmlFor="filtro-categoria" className="field-label">
              Categoría de especialidad
            </label>
            <select
              id="filtro-categoria"
              className="field-select"
              value={categoriaId}
              onChange={(e) => {
                setCategoriaId(e.target.value);
                setPagina(0);
              }}
            >
              <option value="">Todas las categorías</option>
              {categorias.map((c) => (
                <option key={c.idCategoria} value={c.idCategoria}>
                  {c.nombre}
                </option>
              ))}
            </select>
          </div>
        </div>
      </section>

      {error && (
        <div style={{ marginBottom: 16 }}>
          <Alert variant="danger">{error}</Alert>
        </div>
      )}

      <section className="card" style={{ padding: 0, overflow: 'hidden' }}>
        {cargando && <div style={{ padding: 24 }}>Cargando solicitudes...</div>}

        {!cargando && resultado && resultado.contenido.length === 0 && (
          <div style={{ padding: 36, textAlign: 'center' }}>
            <Search size={28} color="var(--color-muted)" aria-hidden="true" />
            <h3 style={{ marginTop: 10 }}>No se encontraron solicitudes</h3>
            <p className="text-muted" style={{ marginTop: 4 }}>
              Ajusta los filtros de búsqueda para consultar otros registros.
            </p>
          </div>
        )}

        {!cargando && resultado && resultado.contenido.length > 0 && (
          <>
            {/* Tabla para escritorio y tableta */}
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Folio</th>
                    <th>Aspirante</th>
                    <th>Institución</th>
                    <th>Categorías</th>
                    <th>Estado</th>
                    <th>Fecha registro</th>
                    <th>Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {resultado.contenido.map((s) => (
                    <tr key={s.idSolicitud}>
                      <td style={{ fontFamily: 'monospace', fontWeight: 600 }}>{s.folio}</td>
                      <td>
                        <div style={{ fontWeight: 600 }}>{s.nombreCompleto}</div>
                        <div className="text-muted">{s.correo}</div>
                      </td>
                      <td>
                        <div>{s.institucion}</div>
                        <div className="text-muted">{s.gradoAcademico}</div>
                      </td>
                      <td>{s.categorias.map((c) => c.nombre).join(', ')}</td>
                      <td>
                        <StatusBadge estado={s.estado} />
                      </td>
                      <td className="text-muted">{formatDateTime(s.fechaSolicitud)}</td>
                      <td>
                        <Link
                          to={`/organizador/solicitudes/${s.idSolicitud}`}
                          className="btn btn-secondary btn-sm"
                        >
                          <Eye size={15} aria-hidden="true" />
                          Consultar
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Tarjetas adaptativas para móvil (Manual §6.1) */}
            <div className="mobile-cards" style={{ padding: 16 }}>
              {resultado.contenido.map((s) => (
                <article
                  key={s.idSolicitud}
                  style={{
                    border: '1px solid var(--color-border-subtle)',
                    borderRadius: 10,
                    padding: 14,
                    display: 'grid',
                    gap: 8,
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                    <strong style={{ fontFamily: 'monospace' }}>{s.folio}</strong>
                    <StatusBadge estado={s.estado} />
                  </div>
                  <div style={{ fontWeight: 600 }}>{s.nombreCompleto}</div>
                  <div className="text-muted">{s.institucion} · {s.correo}</div>
                  <div className="text-muted">Categorías: {s.categorias.map((c) => c.nombre).join(', ')}</div>
                  <Link
                    to={`/organizador/solicitudes/${s.idSolicitud}`}
                    className="btn btn-primary btn-sm btn-block"
                  >
                    <Eye size={15} aria-hidden="true" />
                    Consultar detalle
                  </Link>
                </article>
              ))}
            </div>

            {/* Paginación (Manual §7) */}
            <div
              style={{
                padding: '14px 20px',
                borderTop: '1px solid var(--color-border-subtle)',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                flexWrap: 'wrap',
                gap: 12,
              }}
            >
              <span className="text-muted">
                Página {resultado.paginaActual + 1} de {Math.max(1, resultado.totalPaginas)} · Total: {resultado.totalRegistros} registro(s)
              </span>
              <div style={{ display: 'flex', gap: 8 }}>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  disabled={resultado.paginaActual <= 0}
                  onClick={() => setPagina((p) => Math.max(0, p - 1))}
                >
                  Anterior
                </button>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  disabled={resultado.paginaActual + 1 >= resultado.totalPaginas}
                  onClick={() => setPagina((p) => p + 1)}
                >
                  Siguiente
                </button>
              </div>
            </div>
          </>
        )}
      </section>
    </AppShell>
  );
}
