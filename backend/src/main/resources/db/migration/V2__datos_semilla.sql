-- =============================================================================
-- Migración V2: Catálogos Oficiales Compartidos (Manual de Diseño v1.0 §9.2)
-- =============================================================================

-- Roles oficiales de la plataforma (RF-COM-02, Manual §3)
INSERT INTO roles (nombre, descripcion) VALUES
    ('ASESOR', 'Asesor responsable del registro y seguimiento de equipos y proyectos'),
    ('EVALUADOR', 'Evaluador científico autorizado y confirmado para calificar proyectos asignados'),
    ('ORGANIZADOR', 'Personal organizador encargado de validar proyectos, aprobar evaluadores y gestionar resultados'),
    ('ADMINISTRADOR', 'Administrador de usuarios, roles, permisos, configuración del evento y auditoría');

-- Categorías oficiales del evento (Manual §9.2: Solo Kids, Junior, Media superior y Superior)
INSERT INTO categorias (nombre, descripcion, activa) VALUES
    ('Kids', 'Nivel primaria y educación básica inicial', TRUE),
    ('Junior', 'Nivel secundaria', TRUE),
    ('Media superior', 'Nivel bachillerato y preparatoria', TRUE),
    ('Superior', 'Nivel licenciatura, ingeniería y posgrado', TRUE);

-- Evento vigente de divulgación científica (fechas amplias para operación y pruebas)
INSERT INTO evento (nombre, descripcion, fecha_inicio, fecha_fin, fecha_inicio_registro, fecha_fin_registro, estado) VALUES
    (
        'Feria Estatal de Divulgación Científica y Tecnológica 2026',
        'Encuentro científico institucional orientado a fomentar la investigación, la innovación tecnológica y la divulgación académica en las áreas de Ciencias Exactas (CE), Ciencias de la Ingeniería (CI), Desarrollo Sustentable (DS), Salud y Alimentación (SA), Sociales y Políticas (SP) y Tecnologías de la Información (TI).',
        DATE '2026-01-15',
        DATE '2027-06-30',
        DATE '2026-01-15',
        DATE '2027-05-31',
        'ACTIVO'
    );
