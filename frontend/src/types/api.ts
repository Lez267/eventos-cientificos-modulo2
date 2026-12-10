export interface ApiResponse<T> {
  exito: boolean;
  mensaje: string;
  codigo: string;
  datos: T;
  erroresCampos?: Record<string, string>;
  marcaTiempo: string;
}

export interface EventoDto {
  idEvento: number;
  nombre: string;
  descripcion: string;
  fechaInicio: string;
  fechaFin: string;
  fechaInicioRegistro: string;
  fechaFinRegistro: string;
  estado: 'BORRADOR' | 'ACTIVO' | 'CERRADO' | 'FINALIZADO';
  registroAbierto: boolean;
}

export interface CategoriaDto {
  idCategoria: number;
  nombre: string;
  descripcion?: string;
}

export interface AreaDto {
  codigo: string;
  nombre: string;
}

export interface CaptchaChallenge {
  token: string;
  pregunta: string;
  expiraEnSegundos: number;
}

export interface DisponibilidadInput {
  fechaInicio: string;
  fechaFin: string;
  disponible: boolean;
}

export interface DisponibilidadDto extends DisponibilidadInput {
  idDisponibilidad: number;
}

export interface UsuarioSesionDto {
  idUsuario: number;
  correo: string;
  nombre: string;
  apellidos: string;
  nombreCompleto: string;
  telefono?: string;
  roles: string[];
}

export interface LoginResponse {
  token: string;
  inactividadMinutos: number;
  usuario: UsuarioSesionDto;
}

export interface RegistroSolicitudResponse {
  folio: string;
  estado: string;
  fechaSolicitud: string;
  siguientePaso: string;
}

export interface EstadoSolicitudDto {
  folio: string;
  nombreAspirante: string;
  estado: string;
  fechaSolicitud: string;
  fechaRespuesta?: string;
  observaciones?: string;
  mensajeOrientacion: string;
}

export interface InvitacionInfoDto {
  folio: string;
  nombreAspirante: string;
  correo: string;
  institucion: string;
  nombreEvento: string;
  fechaInicioEvento: string;
  fechaFinEvento: string;
  expiraEn: string;
  categorias: CategoriaDto[];
  disponibilidades: DisponibilidadDto[];
}

export interface ActivacionResponse {
  folio: string;
  correo: string;
  nombreCompleto: string;
  estado: string;
  fechaAutorizacion: string;
}

export interface DictamenResponse {
  idSolicitud: number;
  folio: string;
  estado: string;
  fechaRespuesta: string;
  enlaceInvitacionDesarrollo?: string;
}

export interface SolicitudResumenDto {
  idSolicitud: number;
  folio: string;
  nombreCompleto: string;
  correo: string;
  institucion: string;
  gradoAcademico: string;
  areasFormacion: string[];
  categorias: CategoriaDto[];
  estado: string;
  fechaSolicitud: string;
  fechaRespuesta?: string;
}

export interface SolicitudDetalleDto extends SolicitudResumenDto {
  idUsuario: number;
  nombre: string;
  apellidos: string;
  telefono: string;
  lineaInvestigacion: string;
  perfilAcademico: string;
  observaciones?: string;
  disponibilidades: DisponibilidadDto[];
}

export interface PaginaSolicitudesDto {
  contenido: SolicitudResumenDto[];
  paginaActual: number;
  totalPaginas: number;
  totalRegistros: number;
}

export interface EvaluadorPerfilDto {
  idEvaluador: number;
  idUsuario: number;
  nombre: string;
  apellidos: string;
  nombreCompleto: string;
  correo: string;
  telefono?: string;
  institucion: string;
  gradoAcademico: string;
  areasFormacion: string[];
  lineaInvestigacion: string;
  perfilAcademico: string;
  fechaAutorizacion: string;
  activo: boolean;
  categorias: CategoriaDto[];
  disponibilidades: DisponibilidadDto[];
}

export interface DistribucionCategoriaDto {
  idCategoria: number;
  categoria: string;
  evaluadoresAutorizados: number;
  solicitudesTotales: number;
}

export interface ActividadRecienteDto {
  idAuditoria: number;
  accion: string;
  tablaAfectada: string;
  detalles: string;
  fecha: string;
}

export interface DashboardModulo2Dto {
  totalSolicitudes: number;
  solicitudesPendientes: number;
  solicitudesAprobadasPorConfirmar: number;
  evaluadoresAutorizados: number;
  institucionesUnicas: number;
  actualizadoEn: string;
  porCategoria: DistribucionCategoriaDto[];
  actividadReciente: ActividadRecienteDto[];
}

export interface NotificacionDto {
  idNotificacion: number;
  idUsuario: number;
  asunto: string;
  mensaje: string;
  fechaEnvio: string;
  leida: boolean;
}
