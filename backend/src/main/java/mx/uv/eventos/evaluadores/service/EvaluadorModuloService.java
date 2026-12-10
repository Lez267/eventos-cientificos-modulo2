package mx.uv.eventos.evaluadores.service;

import mx.uv.eventos.auth.entity.Rol;
import mx.uv.eventos.auth.entity.TokenSeguridad;
import mx.uv.eventos.auth.entity.Usuario;
import mx.uv.eventos.auth.entity.UsuarioRol;
import mx.uv.eventos.auth.repository.RolRepository;
import mx.uv.eventos.auth.repository.TokenSeguridadRepository;
import mx.uv.eventos.auth.repository.UsuarioRepository;
import mx.uv.eventos.auth.repository.UsuarioRolRepository;
import mx.uv.eventos.catalog.dto.CatalogoDtos;
import mx.uv.eventos.catalog.dto.CatalogoDtos.CategoriaDto;
import mx.uv.eventos.catalog.entity.Categoria;
import mx.uv.eventos.catalog.entity.Evento;
import mx.uv.eventos.catalog.repository.CategoriaRepository;
import mx.uv.eventos.catalog.repository.EventoRepository;
import mx.uv.eventos.common.api.ApiException;
import mx.uv.eventos.common.audit.Auditoria;
import mx.uv.eventos.common.audit.AuditoriaRepository;
import mx.uv.eventos.common.audit.AuditoriaService;
import mx.uv.eventos.common.mail.Notificacion;
import mx.uv.eventos.common.mail.NotificacionRepository;
import mx.uv.eventos.common.mail.NotificacionService;
import mx.uv.eventos.common.security.AuthUserPrincipal;
import mx.uv.eventos.common.security.CaptchaService;
import mx.uv.eventos.common.security.PasswordPolicy;
import mx.uv.eventos.common.security.RateLimitService;
import mx.uv.eventos.evaluadores.dto.EvaluadorDtos.*;
import mx.uv.eventos.evaluadores.entity.*;
import mx.uv.eventos.evaluadores.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EvaluadorModuloService {

    private static final List<String> ESTADOS_ACTIVOS_DUPLICADO = List.of(
            SolicitudEvaluador.ESTADO_PENDIENTE,
            SolicitudEvaluador.ESTADO_APROBADA,
            SolicitudEvaluador.ESTADO_CONFIRMADA
    );

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final TokenSeguridadRepository tokenSeguridadRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final SolicitudEvaluadorRepository solicitudRepository;
    private final SolicitudCategoriaRepository solicitudCategoriaRepository;
    private final SolicitudDisponibilidadRepository solicitudDisponibilidadRepository;
    private final EvaluadorRepository evaluadorRepository;
    private final EvaluadorCategoriaRepository evaluadorCategoriaRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final NotificacionRepository notificacionRepository;
    private final AuditoriaRepository auditoriaRepository;

    private final PasswordEncoder passwordEncoder;
    private final CaptchaService captchaService;
    private final RateLimitService rateLimitService;
    private final NotificacionService notificacionService;
    private final AuditoriaService auditoriaService;

    private final String frontendUrl;
    private final long invitationExpirationHours;
    private final boolean exposeDevLinks;

    public EvaluadorModuloService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            UsuarioRolRepository usuarioRolRepository,
            TokenSeguridadRepository tokenSeguridadRepository,
            CategoriaRepository categoriaRepository,
            EventoRepository eventoRepository,
            SolicitudEvaluadorRepository solicitudRepository,
            SolicitudCategoriaRepository solicitudCategoriaRepository,
            SolicitudDisponibilidadRepository solicitudDisponibilidadRepository,
            EvaluadorRepository evaluadorRepository,
            EvaluadorCategoriaRepository evaluadorCategoriaRepository,
            DisponibilidadRepository disponibilidadRepository,
            NotificacionRepository notificacionRepository,
            AuditoriaRepository auditoriaRepository,
            PasswordEncoder passwordEncoder,
            CaptchaService captchaService,
            RateLimitService rateLimitService,
            NotificacionService notificacionService,
            AuditoriaService auditoriaService,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl,
            @Value("${app.security.invitation-expiration-hours:72}") long invitationExpirationHours,
            @Value("${app.expose-dev-links:true}") boolean exposeDevLinks
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.usuarioRolRepository = usuarioRolRepository;
        this.tokenSeguridadRepository = tokenSeguridadRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.solicitudRepository = solicitudRepository;
        this.solicitudCategoriaRepository = solicitudCategoriaRepository;
        this.solicitudDisponibilidadRepository = solicitudDisponibilidadRepository;
        this.evaluadorRepository = evaluadorRepository;
        this.evaluadorCategoriaRepository = evaluadorCategoriaRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.notificacionRepository = notificacionRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.passwordEncoder = passwordEncoder;
        this.captchaService = captchaService;
        this.rateLimitService = rateLimitService;
        this.notificacionService = notificacionService;
        this.auditoriaService = auditoriaService;
        this.frontendUrl = frontendUrl;
        this.invitationExpirationHours = invitationExpirationHours;
        this.exposeDevLinks = exposeDevLinks;
    }

    // =========================================================================
    // 1. FLUJO PÚBLICO (RF-EVA-01 .. RF-EVA-05, Manual §8.3)
    // =========================================================================

    @Transactional
    public RegistroSolicitudResponse registrarSolicitud(RegistroSolicitudRequest req, String ipOrigen) {
        // RNF-SEG-08: Rate limit y CAPTCHA
        rateLimitService.verificar("registro-evaluador:" + ipOrigen, 10, 600);
        captchaService.validar(req.captchaToken(), req.captchaRespuesta());

        // Validar periodo abierto en servidor (Manual §9.2)
        Evento evento = obtenerEventoActivoParaRegistro();

        // Validar áreas de formación oficiales (CE, CI, DS, SA, SP, TI)
        List<String> areasLimpias = validarAreas(req.areasFormacion());

        // Validar categorías contra catálogo compartido (RF-EVA-03)
        List<Categoria> categorias = validarCategorias(req.categoriasIds());

        // Validar rangos de disponibilidad contra fechas del evento (RF-EVA-04)
        validarDisponibilidades(req.disponibilidades(), evento);

        String correoNormalizado = req.correo().trim().toLowerCase();

        // RF-EVA-02 y Manual §9.4: Detectar duplicados SIN revelar información privada de otro registro
        if (solicitudRepository.existsByUsuarioCorreoIgnoreCaseAndEstadoIn(correoNormalizado, ESTADOS_ACTIVOS_DUPLICADO)) {
            auditoriaService.registrarEventoSeguridad(null, "REGISTRO_DUPLICADO_BLOQUEADO", "solicitudes_evaluador", null,
                    "Se bloqueó un intento de solicitud duplicada desde IP " + ipOrigen);
            throw ApiException.conflict("SOLICITUD_EXISTENTE",
                    "Ya existe una solicitud activa asociada a este correo institucional. "
                            + "Puedes verificar el estado en la sección de consulta o contactar a la organización.");
        }

        // Crear o reutilizar usuario inactivo (NUNCA otorgar rol EVALUADOR ni activar cuenta aquí: RN-EVA-03 / RF-EVA-05)
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado).orElse(null);
        if (usuario == null) {
            String contrasenaAleatoria = passwordEncoder.encode(PasswordPolicy.generarTokenSeguro());
            usuario = usuarioRepository.save(new Usuario(
                    correoNormalizado,
                    contrasenaAleatoria,
                    req.nombre().trim(),
                    req.apellidos().trim(),
                    req.telefono().trim(),
                    false
            ));
        } else {
            // Si el usuario ya tenía cuenta activa con otro rol (e.g. organizador), impedir auto-registro ambiguo
            if (usuario.isActivo()) {
                throw ApiException.conflict("CUENTA_EXISTENTE",
                        "Este correo institucional ya se encuentra registrado en la plataforma. Contacta al organizador para asistencia.");
            }
            usuario.setNombre(req.nombre().trim());
            usuario.setApellidos(req.apellidos().trim());
            usuario.setTelefono(req.telefono().trim());
            usuario = usuarioRepository.save(usuario);
        }

        SolicitudEvaluador solicitud = new SolicitudEvaluador();
        solicitud.setFolio(generarFolioUnico());
        solicitud.setUsuario(usuario);
        solicitud.setInstitucion(req.institucion().trim());
        solicitud.setGradoAcademico(req.gradoAcademico().trim());
        solicitud.setAreasFormacion(String.join(",", areasLimpias));
        solicitud.setLineaInvestigacion(req.lineaInvestigacion().trim());
        solicitud.setPerfilAcademico(req.perfilAcademico().trim());
        solicitud.setEstado(SolicitudEvaluador.ESTADO_PENDIENTE);
        solicitud.setFechaSolicitud(LocalDateTime.now());
        solicitud.setConsentimientoPrivacidad(true);
        solicitud = solicitudRepository.save(solicitud);

        for (Categoria cat : categorias) {
            solicitudCategoriaRepository.save(new SolicitudCategoria(solicitud.getIdSolicitud(), cat));
        }
        for (DisponibilidadInput disp : req.disponibilidades()) {
            solicitudDisponibilidadRepository.save(new SolicitudDisponibilidad(
                    solicitud.getIdSolicitud(),
                    disp.fechaInicio(),
                    disp.fechaFin(),
                    disp.disponible()
            ));
        }

        notificacionService.enviar(
                usuario.getIdUsuario(),
                usuario.getCorreo(),
                "Solicitud de evaluador recibida - Folio " + solicitud.getFolio(),
                "Hola " + usuario.getNombreCompleto() + ",\n\n"
                        + "Tu solicitud para participar como evaluador en " + evento.getNombre()
                        + " fue recibida correctamente con el folio " + solicitud.getFolio() + ".\n\n"
                        + "El equipo organizador revisará tu perfil académico y te notificaremos el resultado por correo electrónico. "
                        + "Recuerda que el envío del registro no activa automáticamente permisos de evaluación."
        );

        auditoriaService.registrar(usuario.getIdUsuario(), "SOLICITUD_EVALUADOR_CREADA", "solicitudes_evaluador",
                solicitud.getIdSolicitud(), "Registro público folio " + solicitud.getFolio() + " en estado PENDIENTE.");

        return new RegistroSolicitudResponse(
                solicitud.getFolio(),
                solicitud.getEstado(),
                solicitud.getFechaSolicitud(),
                "Tu registro se recibió correctamente. El organizador revisará la información y te notificaremos por correo electrónico."
        );
    }

    @Transactional(readOnly = true)
    public EstadoSolicitudDto consultarEstado(ConsultaEstadoRequest req, String ipOrigen) {
        rateLimitService.verificar("consulta-estado:" + ipOrigen, 20, 300);

        SolicitudEvaluador sol = solicitudRepository.findByFolioIgnoreCase(req.folio().trim())
                .filter(s -> s.getUsuario().getCorreo().equalsIgnoreCase(req.correo().trim()))
                .orElseThrow(() -> ApiException.notFound(
                        "La información solicitada no está disponible o los datos ingresados no coinciden con una solicitud registrada."));

        String orientacion = switch (sol.getEstado()) {
            case SolicitudEvaluador.ESTADO_PENDIENTE ->
                    "Tu solicitud se encuentra en revisión por parte del equipo organizador. Recibirás una notificación por correo cuando se emita un dictamen.";
            case SolicitudEvaluador.ESTADO_APROBADA ->
                    "Tu solicitud fue aprobada. Revisa tu correo institucional y utiliza el enlace seguro de invitación para confirmar tu participación y activar tu cuenta.";
            case SolicitudEvaluador.ESTADO_CONFIRMADA ->
                    "Tu cuenta de evaluador ya se encuentra confirmada y activa. Puedes iniciar sesión para gestionar tu disponibilidad y consultar tus futuras asignaciones.";
            case SolicitudEvaluador.ESTADO_RECHAZADA ->
                    "Tu solicitud no fue aprobada en esta convocatoria. Consulta las observaciones emitidas por el organizador.";
            case SolicitudEvaluador.ESTADO_DECLINADA ->
                    "Registraste que declinas la invitación para participar como evaluador en esta edición.";
            default -> "Estado registrado en el sistema.";
        };

        return new EstadoSolicitudDto(
                sol.getFolio(),
                sol.getUsuario().getNombreCompleto(),
                sol.getEstado(),
                sol.getFechaSolicitud(),
                sol.getFechaRespuesta(),
                sol.getObservaciones(),
                orientacion
        );
    }

    @Transactional(readOnly = true)
    public InvitacionInfoDto obtenerInfoInvitacion(String tokenPlano) {
        TokenSeguridad token = obtenerTokenInvitacionValido(tokenPlano);
        SolicitudEvaluador sol = solicitudRepository.findById(token.getIdReferencia())
                .orElseThrow(() -> ApiException.notFound("La invitación ya no se encuentra disponible."));

        if (!SolicitudEvaluador.ESTADO_APROBADA.equals(sol.getEstado())) {
            throw ApiException.badRequest("INVITACION_NO_DISPONIBLE",
                    "Esta invitación ya fue atendida o ya no se encuentra vigente.");
        }

        Evento evento = eventoRepository.findFirstByOrderByIdEventoDesc()
                .orElseThrow(() -> ApiException.notFound("No existe un evento configurado."));

        List<CategoriaDto> categorias = solicitudCategoriaRepository.findByIdIdSolicitud(sol.getIdSolicitud()).stream()
                .map(sc -> new CategoriaDto(sc.getCategoria().getIdCategoria(), sc.getCategoria().getNombre(), sc.getCategoria().getDescripcion()))
                .toList();

        List<DisponibilidadDto> disponibilidades = solicitudDisponibilidadRepository
                .findByIdSolicitudOrderByFechaInicioAsc(sol.getIdSolicitud()).stream()
                .map(d -> new DisponibilidadDto(d.getIdSolDisponibilidad(), d.getFechaInicio(), d.getFechaFin(), d.isDisponible()))
                .toList();

        return new InvitacionInfoDto(
                sol.getFolio(),
                sol.getUsuario().getNombreCompleto(),
                sol.getUsuario().getCorreo(),
                sol.getInstitucion(),
                evento.getNombre(),
                evento.getFechaInicio(),
                evento.getFechaFin(),
                token.getExpiraEn(),
                categorias,
                disponibilidades
        );
    }

    /**
     * Confirmación y activación del evaluador (RF-EVA-09, RN-EVA-05, Manual §8.3):
     * ÚNICO punto donde se crea el registro en `evaluadores`, se habilita `usuarios.activo = true`
     * y se asigna el rol `EVALUADOR` en `usuario_rol`.
     */
    @Transactional
    public ActivacionResponse confirmarInvitacion(ConfirmarInvitacionRequest req) {
        PasswordPolicy.validar(req.contrasena());

        TokenSeguridad token = obtenerTokenInvitacionValido(req.token());
        SolicitudEvaluador sol = solicitudRepository.findById(token.getIdReferencia())
                .orElseThrow(() -> ApiException.notFound("La solicitud asociada no está disponible."));

        if (!SolicitudEvaluador.ESTADO_APROBADA.equals(sol.getEstado())) {
            throw ApiException.badRequest("INVITACION_NO_DISPONIBLE",
                    "Esta solicitud no se encuentra pendiente de confirmación.");
        }

        Usuario usuario = sol.getUsuario();
        usuario.setContrasena(passwordEncoder.encode(req.contrasena()));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);

        Rol rolEvaluador = rolRepository.findByNombre("EVALUADOR")
                .orElseThrow(() -> new IllegalStateException("Rol EVALUADOR no configurado en catálogo."));
        if (!usuarioRolRepository.existsByIdIdUsuarioAndRolNombre(usuario.getIdUsuario(), "EVALUADOR")) {
            usuarioRolRepository.save(new UsuarioRol(usuario.getIdUsuario(), rolEvaluador));
        }

        LocalDateTime ahora = LocalDateTime.now();
        Evaluador evaluador = evaluadorRepository.findByUsuarioIdUsuario(usuario.getIdUsuario())
                .orElseGet(Evaluador::new);
        evaluador.setUsuario(usuario);
        evaluador.setInstitucion(sol.getInstitucion());
        evaluador.setGradoAcademico(sol.getGradoAcademico());
        evaluador.setAreasFormacion(sol.getAreasFormacion());
        evaluador.setLineaInvestigacion(sol.getLineaInvestigacion());
        evaluador.setPerfilAcademico(sol.getPerfilAcademico());
        evaluador.setFechaAutorizacion(ahora);
        evaluador.setActivo(true);
        evaluador = evaluadorRepository.save(evaluador);

        // Transferir categorías y disponibilidad de la solicitud al evaluador autorizado (sin duplicar registros)
        evaluadorCategoriaRepository.deleteByIdIdEvaluador(evaluador.getIdEvaluador());
        for (SolicitudCategoria sc : solicitudCategoriaRepository.findByIdIdSolicitud(sol.getIdSolicitud())) {
            evaluadorCategoriaRepository.save(new EvaluadorCategoria(evaluador.getIdEvaluador(), sc.getCategoria()));
        }

        disponibilidadRepository.deleteByIdEvaluador(evaluador.getIdEvaluador());
        for (SolicitudDisponibilidad sd : solicitudDisponibilidadRepository.findByIdSolicitudOrderByFechaInicioAsc(sol.getIdSolicitud())) {
            disponibilidadRepository.save(new Disponibilidad(
                    evaluador.getIdEvaluador(),
                    sd.getFechaInicio(),
                    sd.getFechaFin(),
                    sd.isDisponible()
            ));
        }

        sol.setEstado(SolicitudEvaluador.ESTADO_CONFIRMADA);
        solicitudRepository.save(sol);

        token.setUsadoEn(ahora);
        tokenSeguridadRepository.save(token);

        notificacionService.enviar(
                usuario.getIdUsuario(),
                usuario.getCorreo(),
                "Cuenta de evaluador activada - Plataforma de Eventos Científicos",
                "Hola " + usuario.getNombreCompleto() + ",\n\n"
                        + "Has confirmado tu participación y tu cuenta de evaluador ya se encuentra habilitada.\n"
                        + "Puedes iniciar sesión en: " + frontendUrl + "/login"
        );

        auditoriaService.registrar(usuario.getIdUsuario(), "EVALUADOR_CONFIRMADO_Y_ACTIVADO", "evaluadores",
                evaluador.getIdEvaluador(), "Rol EVALUADOR habilitado y perfil creado para folio " + sol.getFolio());

        return new ActivacionResponse(
                sol.getFolio(),
                usuario.getCorreo(),
                usuario.getNombreCompleto(),
                sol.getEstado(),
                evaluador.getFechaAutorizacion()
        );
    }

    @Transactional
    public void declinarInvitacion(DeclinarInvitacionRequest req) {
        TokenSeguridad token = obtenerTokenInvitacionValido(req.token());
        SolicitudEvaluador sol = solicitudRepository.findById(token.getIdReferencia())
                .orElseThrow(() -> ApiException.notFound("La solicitud asociada no está disponible."));

        if (!SolicitudEvaluador.ESTADO_APROBADA.equals(sol.getEstado())) {
            throw ApiException.badRequest("INVITACION_NO_DISPONIBLE",
                    "Esta invitación ya fue atendida previamente.");
        }

        sol.setEstado(SolicitudEvaluador.ESTADO_DECLINADA);
        if (req.motivo() != null && !req.motivo().isBlank()) {
            sol.setObservaciones("Invitación declinada por el aspirante: " + req.motivo().trim());
        } else {
            sol.setObservaciones("Invitación declinada por el aspirante.");
        }
        solicitudRepository.save(sol);

        token.setUsadoEn(LocalDateTime.now());
        tokenSeguridadRepository.save(token);

        auditoriaService.registrar(sol.getUsuario().getIdUsuario(), "INVITACION_DECLINADA", "solicitudes_evaluador",
                sol.getIdSolicitud(), "El aspirante declinó la invitación para el folio " + sol.getFolio());
    }

    // =========================================================================
    // 2. PANEL DEL ORGANIZADOR (RF-EVA-06, RF-EVA-07, RF-EVA-08, RF-ADM-04/05)
    // =========================================================================

    @Transactional(readOnly = true)
    public DashboardModulo2Dto obtenerDashboard() {
        long totalSolicitudes = solicitudRepository.count();
        long pendientes = solicitudRepository.countByEstado(SolicitudEvaluador.ESTADO_PENDIENTE);
        long aprobadasPorConfirmar = solicitudRepository.countByEstado(SolicitudEvaluador.ESTADO_APROBADA);
        long evaluadoresAutorizados = evaluadorRepository.countByActivoTrue();

        Set<String> instituciones = solicitudRepository.findAll().stream()
                .map(s -> s.getInstitucion().trim().toLowerCase())
                .collect(Collectors.toSet());

        List<Categoria> categorias = categoriaRepository.findByActivaTrueOrderByIdCategoriaAsc();
        List<SolicitudCategoria> todasSolCats = solicitudCategoriaRepository.findAll();
        Map<Integer, Long> conteoSolPorCat = todasSolCats.stream()
                .collect(Collectors.groupingBy(sc -> sc.getId().getIdCategoria(), Collectors.counting()));

        List<DistribucionCategoriaDto> porCategoria = categorias.stream()
                .map(c -> new DistribucionCategoriaDto(
                        c.getIdCategoria(),
                        c.getNombre(),
                        evaluadorCategoriaRepository.countByIdIdCategoria(c.getIdCategoria()),
                        conteoSolPorCat.getOrDefault(c.getIdCategoria(), 0L)
                ))
                .toList();

        List<ActividadRecienteDto> actividad = auditoriaRepository.findTop10ByOrderByFechaDesc().stream()
                .map(a -> new ActividadRecienteDto(
                        a.getIdAuditoria(),
                        a.getAccion(),
                        a.getTablaAfectada(),
                        a.getDetalles(),
                        a.getFecha()
                ))
                .toList();

        return new DashboardModulo2Dto(
                totalSolicitudes,
                pendientes,
                aprobadasPorConfirmar,
                evaluadoresAutorizados,
                instituciones.size(),
                LocalDateTime.now(),
                porCategoria,
                actividad
        );
    }

    @Transactional(readOnly = true)
    public PaginaSolicitudesDto listarSolicitudes(String estado, String busqueda, Integer categoriaId, int pagina, int tamano) {
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.min(Math.max(1, tamano), 50);

        Page<SolicitudEvaluador> page = solicitudRepository.buscarConFiltros(
                estado != null ? estado.trim().toUpperCase() : null,
                busqueda != null ? busqueda.trim() : null,
                PageRequest.of(paginaSegura, tamanoSeguro)
        );

        List<SolicitudResumenDto> items = page.getContent().stream()
                .map(this::toResumenDto)
                .filter(dto -> categoriaId == null || dto.categorias().stream().anyMatch(c -> c.idCategoria().equals(categoriaId)))
                .toList();

        return new PaginaSolicitudesDto(
                items,
                page.getNumber(),
                page.getTotalPages(),
                categoriaId == null ? page.getTotalElements() : items.size()
        );
    }

    @Transactional(readOnly = true)
    public SolicitudDetalleDto obtenerDetalleSolicitud(Integer idSolicitud) {
        SolicitudEvaluador sol = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> ApiException.notFound("La solicitud indicada no está disponible."));

        List<CategoriaDto> categorias = solicitudCategoriaRepository.findByIdIdSolicitud(idSolicitud).stream()
                .map(sc -> new CategoriaDto(sc.getCategoria().getIdCategoria(), sc.getCategoria().getNombre(), sc.getCategoria().getDescripcion()))
                .toList();

        List<DisponibilidadDto> disponibilidades = solicitudDisponibilidadRepository
                .findByIdSolicitudOrderByFechaInicioAsc(idSolicitud).stream()
                .map(d -> new DisponibilidadDto(d.getIdSolDisponibilidad(), d.getFechaInicio(), d.getFechaFin(), d.isDisponible()))
                .toList();

        Usuario u = sol.getUsuario();
        return new SolicitudDetalleDto(
                sol.getIdSolicitud(),
                sol.getFolio(),
                u.getIdUsuario(),
                u.getNombre(),
                u.getApellidos(),
                u.getNombreCompleto(),
                u.getCorreo(),
                u.getTelefono(),
                sol.getInstitucion(),
                sol.getGradoAcademico(),
                parseAreas(sol.getAreasFormacion()),
                sol.getLineaInvestigacion(),
                sol.getPerfilAcademico(),
                sol.getEstado(),
                sol.getFechaSolicitud(),
                sol.getFechaRespuesta(),
                sol.getObservaciones(),
                categorias,
                disponibilidades
        );
    }

    @Transactional
    public DictamenResponse aprobarSolicitud(Integer idSolicitud, DictamenSolicitudRequest req, AuthUserPrincipal organizador) {
        SolicitudEvaluador sol = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> ApiException.notFound("La solicitud indicada no está disponible."));

        if (!SolicitudEvaluador.ESTADO_PENDIENTE.equals(sol.getEstado())) {
            throw ApiException.conflict("ESTADO_NO_PERMITIDO",
                    "Solo se pueden aprobar solicitudes que se encuentren en estado pendiente.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        sol.setEstado(SolicitudEvaluador.ESTADO_APROBADA);
        sol.setFechaRespuesta(ahora);
        sol.setIdRevisor(organizador.getIdUsuario());
        sol.setObservaciones(req != null && req.observaciones() != null && !req.observaciones().isBlank()
                ? req.observaciones().trim()
                : "Solicitud aprobada por el comité organizador.");
        solicitudRepository.save(sol);

        // Generar enlace seguro de confirmación de un solo uso con expiración (Manual §8.3)
        List<TokenSeguridad> anteriores = tokenSeguridadRepository
                .findByIdUsuarioAndTipoAndUsadoEnIsNull(sol.getUsuario().getIdUsuario(), TokenSeguridad.TIPO_CONFIRMACION_EVALUADOR);
        anteriores.forEach(t -> t.setUsadoEn(ahora));
        tokenSeguridadRepository.saveAll(anteriores);

        String tokenPlano = PasswordPolicy.generarTokenSeguro();
        String tokenHash = PasswordPolicy.sha256Hex(tokenPlano);
        LocalDateTime expiraEn = ahora.plusHours(invitationExpirationHours);
        tokenSeguridadRepository.save(new TokenSeguridad(
                tokenHash,
                TokenSeguridad.TIPO_CONFIRMACION_EVALUADOR,
                sol.getUsuario().getIdUsuario(),
                sol.getIdSolicitud(),
                expiraEn
        ));

        String enlace = frontendUrl + "/confirmar-invitacion?token=" + tokenPlano;
        Evento evento = eventoRepository.findFirstByOrderByIdEventoDesc().orElse(null);
        String nombreEvento = evento != null ? evento.getNombre() : "Evento Científico";

        notificacionService.enviar(
                sol.getUsuario().getIdUsuario(),
                sol.getUsuario().getCorreo(),
                "Solicitud aprobada - Confirma tu participación como evaluador (" + sol.getFolio() + ")",
                "Hola " + sol.getUsuario().getNombreCompleto() + ",\n\n"
                        + "Nos complace informarte que tu solicitud (" + sol.getFolio() + ") para participar como evaluador en "
                        + nombreEvento + " ha sido APROBADA.\n\n"
                        + "Para confirmar tu participación, establecer tu contraseña segura y activar tus permisos de evaluador, "
                        + "ingresa al siguiente enlace único (válido por " + invitationExpirationHours + " horas):\n"
                        + enlace + "\n\n"
                        + "Observaciones del organizador: " + sol.getObservaciones()
        );

        auditoriaService.registrar(organizador.getIdUsuario(), "SOLICITUD_EVALUADOR_APROBADA", "solicitudes_evaluador",
                sol.getIdSolicitud(), "Aprobada solicitud " + sol.getFolio() + " y emitido token de confirmación.");

        return new DictamenResponse(
                sol.getIdSolicitud(),
                sol.getFolio(),
                sol.getEstado(),
                sol.getFechaRespuesta(),
                exposeDevLinks ? enlace : null
        );
    }

    @Transactional
    public DictamenResponse rechazarSolicitud(Integer idSolicitud, DictamenSolicitudRequest req, AuthUserPrincipal organizador) {
        SolicitudEvaluador sol = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> ApiException.notFound("La solicitud indicada no está disponible."));

        if (!SolicitudEvaluador.ESTADO_PENDIENTE.equals(sol.getEstado())) {
            throw ApiException.conflict("ESTADO_NO_PERMITIDO",
                    "Solo se pueden rechazar solicitudes que se encuentren en estado pendiente.");
        }

        if (req == null || req.observaciones() == null || req.observaciones().trim().length() < 10) {
            throw ApiException.badRequest("MOTIVO_REQUERIDO",
                    "Indica el motivo del rechazo (mínimo 10 caracteres) para notificar adecuadamente al aspirante.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        sol.setEstado(SolicitudEvaluador.ESTADO_RECHAZADA);
        sol.setFechaRespuesta(ahora);
        sol.setIdRevisor(organizador.getIdUsuario());
        sol.setObservaciones(req.observaciones().trim());
        solicitudRepository.save(sol);

        notificacionService.enviar(
                sol.getUsuario().getIdUsuario(),
                sol.getUsuario().getCorreo(),
                "Resolución de solicitud de evaluador (" + sol.getFolio() + ")",
                "Hola " + sol.getUsuario().getNombreCompleto() + ",\n\n"
                        + "Agradecemos tu interés en participar como evaluador. Tras la revisión de tu solicitud ("
                        + sol.getFolio() + "), en esta ocasión no fue posible aprobar tu participación.\n\n"
                        + "Observaciones: " + sol.getObservaciones()
        );

        auditoriaService.registrar(organizador.getIdUsuario(), "SOLICITUD_EVALUADOR_RECHAZADA", "solicitudes_evaluador",
                sol.getIdSolicitud(), "Rechazada solicitud " + sol.getFolio() + ". Motivo registrado.");

        return new DictamenResponse(
                sol.getIdSolicitud(),
                sol.getFolio(),
                sol.getEstado(),
                sol.getFechaRespuesta(),
                null
        );
    }

    @Transactional(readOnly = true)
    public List<EvaluadorPerfilDto> listarEvaluadoresParaOrganizador(Boolean soloActivos) {
        List<Evaluador> lista = Boolean.TRUE.equals(soloActivos)
                ? evaluadorRepository.findByActivoTrueOrderByFechaAutorizacionDesc()
                : evaluadorRepository.findAllByOrderByFechaAutorizacionDesc();
        return lista.stream().map(this::toEvaluadorPerfilDto).toList();
    }

    @Transactional
    public EvaluadorPerfilDto cambiarEstadoEvaluador(Integer idEvaluador, boolean activo, AuthUserPrincipal organizador) {
        Evaluador evaluador = evaluadorRepository.findById(idEvaluador)
                .orElseThrow(() -> ApiException.notFound("El evaluador indicado no está disponible."));
        evaluador.setActivo(activo);
        evaluador = evaluadorRepository.save(evaluador);

        auditoriaService.registrar(organizador.getIdUsuario(),
                activo ? "EVALUADOR_REACTIVADO" : "EVALUADOR_DESACTIVADO",
                "evaluadores",
                evaluador.getIdEvaluador(),
                "Estado operativo actualizado a activo=" + activo);

        return toEvaluadorPerfilDto(evaluador);
    }

    @Transactional(readOnly = true)
    public List<ActividadRecienteDto> listarAuditoria(int limite) {
        int lim = Math.min(Math.max(1, limite), 100);
        return auditoriaRepository.findAllByOrderByFechaDesc(PageRequest.of(0, lim))
                .getContent().stream()
                .map(a -> new ActividadRecienteDto(
                        a.getIdAuditoria(),
                        a.getAccion(),
                        a.getTablaAfectada(),
                        a.getDetalles(),
                        a.getFecha()
                ))
                .toList();
    }

    // =========================================================================
    // 3. ÁREA DEL EVALUADOR AUTORIZADO (RF-EVA-04, RF-EVA-10, RNF-SEG-02)
    // =========================================================================

    @Transactional(readOnly = true)
    public EvaluadorPerfilDto obtenerMiPerfil(AuthUserPrincipal principal) {
        Evaluador evaluador = evaluadorRepository.findByUsuarioIdUsuario(principal.getIdUsuario())
                .orElseThrow(() -> ApiException.forbidden("Tu cuenta aún no está autorizada como evaluador."));
        return toEvaluadorPerfilDto(evaluador);
    }

    @Transactional
    public EvaluadorPerfilDto actualizarMisPreferencias(ActualizarPreferenciasRequest req, AuthUserPrincipal principal) {
        Evaluador evaluador = evaluadorRepository.findByUsuarioIdUsuario(principal.getIdUsuario())
                .orElseThrow(() -> ApiException.forbidden("Tu cuenta aún no está autorizada como evaluador."));

        if (!evaluador.isActivo()) {
            throw ApiException.forbidden("Tu perfil de evaluador se encuentra inactivo. Contacta a la organización.");
        }

        Evento evento = eventoRepository.findFirstByOrderByIdEventoDesc()
                .orElseThrow(() -> ApiException.notFound("No existe un evento configurado."));
        if ("CERRADO".equalsIgnoreCase(evento.getEstado()) || "FINALIZADO".equalsIgnoreCase(evento.getEstado())) {
            throw ApiException.badRequest("EVENTO_CERRADO",
                    "El evento ha finalizado y ya no permite modificar preferencias ni disponibilidad.");
        }

        List<Categoria> categorias = validarCategorias(req.categoriasIds());
        validarDisponibilidades(req.disponibilidades(), evento);

        evaluadorCategoriaRepository.deleteByIdIdEvaluador(evaluador.getIdEvaluador());
        evaluadorCategoriaRepository.flush();
        for (Categoria cat : categorias) {
            evaluadorCategoriaRepository.save(new EvaluadorCategoria(evaluador.getIdEvaluador(), cat));
        }

        disponibilidadRepository.deleteByIdEvaluador(evaluador.getIdEvaluador());
        disponibilidadRepository.flush();
        for (DisponibilidadInput d : req.disponibilidades()) {
            disponibilidadRepository.save(new Disponibilidad(
                    evaluador.getIdEvaluador(),
                    d.fechaInicio(),
                    d.fechaFin(),
                    d.disponible()
            ));
        }

        auditoriaService.registrar(principal.getIdUsuario(), "EVALUADOR_PREFERENCIAS_ACTUALIZADAS", "evaluadores",
                evaluador.getIdEvaluador(), "Actualizadas " + categorias.size() + " categorías y "
                        + req.disponibilidades().size() + " periodos de disponibilidad.");

        return toEvaluadorPerfilDto(evaluador);
    }

    @Transactional(readOnly = true)
    public List<Notificacion> listarMisNotificaciones(AuthUserPrincipal principal) {
        return notificacionRepository.findByIdUsuarioOrderByFechaEnvioDesc(principal.getIdUsuario());
    }

    @Transactional
    public void marcarNotificacionLeida(Integer idNotificacion, AuthUserPrincipal principal) {
        Notificacion notif = notificacionRepository
                .findByIdNotificacionAndIdUsuario(idNotificacion, principal.getIdUsuario())
                .orElseThrow(() -> ApiException.notFound("La notificación indicada no está disponible."));
        notif.setLeida(true);
        notificacionRepository.save(notif);
    }

    // =========================================================================
    // 4. INTEGRACIÓN CON MÓDULO 3: ASIGNACIÓN Y EVALUACIÓN (RF-EVA-11)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<EvaluadorIntegracionDto> listarEvaluadoresParaModulo3(Integer categoriaId) {
        return evaluadorRepository.findByActivoTrueOrderByFechaAutorizacionDesc().stream()
                .map(this::toIntegracionDto)
                .filter(dto -> categoriaId == null || dto.categorias().stream().anyMatch(c -> c.idCategoria().equals(categoriaId)))
                .toList();
    }

    // =========================================================================
    // UTILIDADES Y VALIDACIONES DE NEGOCIO
    // =========================================================================

    private Evento obtenerEventoActivoParaRegistro() {
        Evento evento = eventoRepository.findFirstByOrderByIdEventoDesc()
                .orElseThrow(() -> ApiException.badRequest("EVENTO_NO_DISPONIBLE",
                        "Actualmente no existe una convocatoria activa."));
        if (!evento.registroAbiertoHoy()) {
            throw ApiException.badRequest("REGISTRO_FUERA_DE_PERIODO",
                    "El periodo de registro ha finalizado. Ya no es posible enviar nuevos registros.");
        }
        return evento;
    }

    private List<String> validarAreas(List<String> areas) {
        List<String> resultado = areas.stream()
                .filter(Objects::nonNull)
                .map(a -> a.trim().toUpperCase())
                .distinct()
                .toList();
        if (resultado.isEmpty() || !CatalogoDtos.AREAS_VALIDAS.containsAll(resultado)) {
            throw ApiException.badRequest("AREA_INVALIDA",
                    "Selecciona únicamente áreas válidas del evento (CE, CI, DS, SA, SP o TI).");
        }
        return resultado;
    }

    private List<Categoria> validarCategorias(List<Integer> ids) {
        List<Integer> unicos = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (unicos.isEmpty()) {
            throw ApiException.badRequest("CATEGORIA_REQUERIDA", "Selecciona al menos una categoría de evaluación.");
        }
        List<Categoria> encontradas = categoriaRepository.findAllById(unicos).stream()
                .filter(Categoria::isActiva)
                .toList();
        if (encontradas.size() != unicos.size()) {
            throw ApiException.badRequest("CATEGORIA_INVALIDA",
                    "Una o más categorías seleccionadas no pertenecen al catálogo activo del evento.");
        }
        return encontradas;
    }

    private void validarDisponibilidades(List<DisponibilidadInput> disponibilidades, Evento evento) {
        if (disponibilidades == null || disponibilidades.isEmpty()) {
            throw ApiException.badRequest("DISPONIBILIDAD_REQUERIDA", "Registra al menos un periodo de disponibilidad.");
        }
        if (disponibilidades.size() > 10) {
            throw ApiException.badRequest("DISPONIBILIDAD_EXCEDIDA", "Puedes registrar un máximo de 10 periodos de disponibilidad.");
        }
        for (DisponibilidadInput d : disponibilidades) {
            if (d.fechaInicio() == null || d.fechaFin() == null) {
                throw ApiException.badRequest("FECHAS_INVALIDAS", "Completa las fechas de inicio y término de tu disponibilidad.");
            }
            if (d.fechaFin().isBefore(d.fechaInicio())) {
                throw ApiException.badRequest("RANGO_FECHAS_INVALIDO",
                        "La fecha de término no puede ser anterior a la fecha de inicio.");
            }
            if (d.fechaInicio().isBefore(evento.getFechaInicio()) || d.fechaFin().isAfter(evento.getFechaFin())) {
                throw ApiException.badRequest("FECHAS_FUERA_EVENTO",
                        "Las fechas de disponibilidad deben estar dentro del periodo del evento ("
                                + evento.getFechaInicio() + " al " + evento.getFechaFin() + ").");
            }
        }
    }

    private TokenSeguridad obtenerTokenInvitacionValido(String tokenPlano) {
        if (tokenPlano == null || tokenPlano.isBlank()) {
            throw ApiException.badRequest("TOKEN_INVALIDO", "El enlace de confirmación no es válido.");
        }
        String hash = PasswordPolicy.sha256Hex(tokenPlano.trim());
        TokenSeguridad token = tokenSeguridadRepository
                .findByTokenHashAndTipo(hash, TokenSeguridad.TIPO_CONFIRMACION_EVALUADOR)
                .orElseThrow(() -> ApiException.badRequest("TOKEN_INVALIDO",
                        "El enlace de confirmación no es válido o ya no está disponible."));
        if (!token.estaDisponible()) {
            throw ApiException.badRequest("TOKEN_EXPIRADO",
                    "Este enlace de confirmación ya fue utilizado o ha expirado. Solicita al organizador una nueva invitación.");
        }
        return token;
    }

    private String generarFolioUnico() {
        String prefijo = "EV-" + String.valueOf(Year.now().getValue()).substring(2) + "-";
        String candidato;
        do {
            String aleatorio = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
            candidato = prefijo + aleatorio;
        } while (solicitudRepository.findByFolioIgnoreCase(candidato).isPresent());
        return candidato;
    }

    private List<String> parseAreas(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private SolicitudResumenDto toResumenDto(SolicitudEvaluador sol) {
        List<CategoriaDto> cats = solicitudCategoriaRepository.findByIdIdSolicitud(sol.getIdSolicitud()).stream()
                .map(sc -> new CategoriaDto(sc.getCategoria().getIdCategoria(), sc.getCategoria().getNombre(), sc.getCategoria().getDescripcion()))
                .toList();
        return new SolicitudResumenDto(
                sol.getIdSolicitud(),
                sol.getFolio(),
                sol.getUsuario().getNombreCompleto(),
                sol.getUsuario().getCorreo(),
                sol.getInstitucion(),
                sol.getGradoAcademico(),
                parseAreas(sol.getAreasFormacion()),
                cats,
                sol.getEstado(),
                sol.getFechaSolicitud(),
                sol.getFechaRespuesta()
        );
    }

    private EvaluadorPerfilDto toEvaluadorPerfilDto(Evaluador ev) {
        List<CategoriaDto> cats = evaluadorCategoriaRepository.findByIdIdEvaluador(ev.getIdEvaluador()).stream()
                .map(ec -> new CategoriaDto(ec.getCategoria().getIdCategoria(), ec.getCategoria().getNombre(), ec.getCategoria().getDescripcion()))
                .toList();
        List<DisponibilidadDto> disps = disponibilidadRepository.findByIdEvaluadorOrderByFechaInicioAsc(ev.getIdEvaluador()).stream()
                .map(d -> new DisponibilidadDto(d.getIdDisponibilidad(), d.getFechaInicio(), d.getFechaFin(), d.isDisponible()))
                .toList();
        Usuario u = ev.getUsuario();
        return new EvaluadorPerfilDto(
                ev.getIdEvaluador(),
                u.getIdUsuario(),
                u.getNombre(),
                u.getApellidos(),
                u.getNombreCompleto(),
                u.getCorreo(),
                u.getTelefono(),
                ev.getInstitucion(),
                ev.getGradoAcademico(),
                parseAreas(ev.getAreasFormacion()),
                ev.getLineaInvestigacion(),
                ev.getPerfilAcademico(),
                ev.getFechaAutorizacion(),
                ev.isActivo(),
                cats,
                disps
        );
    }

    private EvaluadorIntegracionDto toIntegracionDto(Evaluador ev) {
        List<CategoriaDto> cats = evaluadorCategoriaRepository.findByIdIdEvaluador(ev.getIdEvaluador()).stream()
                .map(ec -> new CategoriaDto(ec.getCategoria().getIdCategoria(), ec.getCategoria().getNombre(), ec.getCategoria().getDescripcion()))
                .toList();
        List<DisponibilidadDto> disps = disponibilidadRepository.findByIdEvaluadorOrderByFechaInicioAsc(ev.getIdEvaluador()).stream()
                .map(d -> new DisponibilidadDto(d.getIdDisponibilidad(), d.getFechaInicio(), d.getFechaFin(), d.isDisponible()))
                .toList();
        return new EvaluadorIntegracionDto(
                ev.getIdEvaluador(),
                ev.getUsuario().getIdUsuario(),
                ev.getUsuario().getNombreCompleto(),
                ev.getInstitucion(),
                ev.getGradoAcademico(),
                parseAreas(ev.getAreasFormacion()),
                ev.isActivo(),
                cats,
                disps
        );
    }
}
