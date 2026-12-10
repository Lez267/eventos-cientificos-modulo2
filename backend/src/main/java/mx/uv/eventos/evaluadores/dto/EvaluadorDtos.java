package mx.uv.eventos.evaluadores.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import mx.uv.eventos.catalog.dto.CatalogoDtos.CategoriaDto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class EvaluadorDtos {

    private EvaluadorDtos() {
    }

    public record DisponibilidadInput(
            @NotNull(message = "Selecciona la fecha de inicio.")
            LocalDate fechaInicio,

            @NotNull(message = "Selecciona la fecha de término.")
            LocalDate fechaFin,

            boolean disponible
    ) {
    }

    public record DisponibilidadDto(
            Integer idDisponibilidad,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            boolean disponible
    ) {
    }

    public record RegistroSolicitudRequest(
            @NotBlank(message = "Completa este campo para continuar.")
            @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres.")
            String nombre,

            @NotBlank(message = "Completa este campo para continuar.")
            @Size(min = 2, max = 100, message = "Los apellidos deben tener entre 2 y 100 caracteres.")
            String apellidos,

            @NotBlank(message = "Completa este campo para continuar.")
            @Email(message = "Revisa el formato del correo institucional e inténtalo nuevamente.")
            @Size(max = 150, message = "El correo no puede superar 150 caracteres.")
            String correo,

            @NotBlank(message = "Completa este campo para continuar.")
            @Pattern(regexp = "^[0-9+()\\-\\s]{8,20}$", message = "Ingresa un número de teléfono válido (8 a 20 caracteres).")
            String telefono,

            @NotBlank(message = "Completa este campo para continuar.")
            @Size(min = 3, max = 180, message = "Indica la institución de procedencia.")
            String institucion,

            @NotBlank(message = "Completa este campo para continuar.")
            @Size(min = 3, max = 120, message = "Indica tu grado académico.")
            String gradoAcademico,

            @NotEmpty(message = "Selecciona al menos un área de formación.")
            List<String> areasFormacion,

            @NotBlank(message = "Completa este campo para continuar.")
            @Size(min = 5, max = 200, message = "Describe tu línea de investigación (mínimo 5 caracteres).")
            String lineaInvestigacion,

            @NotBlank(message = "Completa este campo para continuar.")
            @Size(min = 30, max = 2500, message = "Describe tu perfil y experiencia académica (mínimo 30 caracteres).")
            String perfilAcademico,

            @NotEmpty(message = "Selecciona al menos una categoría de evaluación.")
            List<Integer> categoriasIds,

            @NotEmpty(message = "Agrega al menos un periodo de disponibilidad.")
            @Valid
            List<DisponibilidadInput> disponibilidades,

            @AssertTrue(message = "Debes aceptar el aviso de privacidad para enviar tu solicitud.")
            boolean aceptoAvisoPrivacidad,

            @NotBlank(message = "Completa la verificación de seguridad.")
            String captchaToken,

            @NotBlank(message = "Completa la verificación de seguridad.")
            String captchaRespuesta
    ) {
    }

    public record RegistroSolicitudResponse(
            String folio,
            String estado,
            LocalDateTime fechaSolicitud,
            String siguientePaso
    ) {
    }

    public record ConsultaEstadoRequest(
            @NotBlank(message = "Ingresa tu folio de seguimiento.")
            String folio,

            @NotBlank(message = "Ingresa el correo institucional registrado.")
            @Email(message = "Revisa el formato del correo institucional.")
            String correo
    ) {
    }

    public record EstadoSolicitudDto(
            String folio,
            String nombreAspirante,
            String estado,
            LocalDateTime fechaSolicitud,
            LocalDateTime fechaRespuesta,
            String observaciones,
            String mensajeOrientacion
    ) {
    }

    public record InvitacionInfoDto(
            String folio,
            String nombreAspirante,
            String correo,
            String institucion,
            String nombreEvento,
            LocalDate fechaInicioEvento,
            LocalDate fechaFinEvento,
            LocalDateTime expiraEn,
            List<CategoriaDto> categorias,
            List<DisponibilidadDto> disponibilidades
    ) {
    }

    public record ConfirmarInvitacionRequest(
            @NotBlank(message = "El enlace de confirmación no es válido.")
            String token,

            @NotBlank(message = "Completa este campo para continuar.")
            @Size(min = 10, max = 128, message = "La contraseña debe tener entre 10 y 128 caracteres.")
            String contrasena
    ) {
    }

    public record DeclinarInvitacionRequest(
            @NotBlank(message = "El enlace de confirmación no es válido.")
            String token,

            @Size(max = 500, message = "El motivo no puede superar 500 caracteres.")
            String motivo
    ) {
    }

    public record ActivacionResponse(
            String folio,
            String correo,
            String nombreCompleto,
            String estado,
            LocalDateTime fechaAutorizacion
    ) {
    }

    public record DictamenSolicitudRequest(
            @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres.")
            String observaciones
    ) {
    }

    public record DictamenResponse(
            Integer idSolicitud,
            String folio,
            String estado,
            LocalDateTime fechaRespuesta,
            String enlaceInvitacionDesarrollo
    ) {
    }

    public record SolicitudResumenDto(
            Integer idSolicitud,
            String folio,
            String nombreCompleto,
            String correo,
            String institucion,
            String gradoAcademico,
            List<String> areasFormacion,
            List<CategoriaDto> categorias,
            String estado,
            LocalDateTime fechaSolicitud,
            LocalDateTime fechaRespuesta
    ) {
    }

    public record SolicitudDetalleDto(
            Integer idSolicitud,
            String folio,
            Integer idUsuario,
            String nombre,
            String apellidos,
            String nombreCompleto,
            String correo,
            String telefono,
            String institucion,
            String gradoAcademico,
            List<String> areasFormacion,
            String lineaInvestigacion,
            String perfilAcademico,
            String estado,
            LocalDateTime fechaSolicitud,
            LocalDateTime fechaRespuesta,
            String observaciones,
            List<CategoriaDto> categorias,
            List<DisponibilidadDto> disponibilidades
    ) {
    }

    public record PaginaSolicitudesDto(
            List<SolicitudResumenDto> contenido,
            int paginaActual,
            int totalPaginas,
            long totalRegistros
    ) {
    }

    public record EvaluadorPerfilDto(
            Integer idEvaluador,
            Integer idUsuario,
            String nombre,
            String apellidos,
            String nombreCompleto,
            String correo,
            String telefono,
            String institucion,
            String gradoAcademico,
            List<String> areasFormacion,
            String lineaInvestigacion,
            String perfilAcademico,
            LocalDateTime fechaAutorizacion,
            boolean activo,
            List<CategoriaDto> categorias,
            List<DisponibilidadDto> disponibilidades
    ) {
    }

    public record ActualizarPreferenciasRequest(
            @NotEmpty(message = "Selecciona al menos una categoría de evaluación.")
            List<Integer> categoriasIds,

            @NotEmpty(message = "Registra al menos un periodo de disponibilidad.")
            @Valid
            List<DisponibilidadInput> disponibilidades
    ) {
    }

    public record EvaluadorIntegracionDto(
            Integer idEvaluador,
            Integer idUsuario,
            String nombreCompleto,
            String institucion,
            String gradoAcademico,
            List<String> areasFormacion,
            boolean activo,
            List<CategoriaDto> categorias,
            List<DisponibilidadDto> disponibilidades
    ) {
    }

    public record DistribucionCategoriaDto(
            Integer idCategoria,
            String categoria,
            long evaluadoresAutorizados,
            long solicitudesTotales
    ) {
    }

    public record ActividadRecienteDto(
            Integer idAuditoria,
            String accion,
            String tablaAfectada,
            String detalles,
            LocalDateTime fecha
    ) {
    }

    public record DashboardModulo2Dto(
            long totalSolicitudes,
            long solicitudesPendientes,
            long solicitudesAprobadasPorConfirmar,
            long evaluadoresAutorizados,
            long institucionesUnicas,
            LocalDateTime actualizadoEn,
            List<DistribucionCategoriaDto> porCategoria,
            List<ActividadRecienteDto> actividadReciente
    ) {
    }
}
