package mx.uv.eventos.auth.service;

import mx.uv.eventos.auth.dto.AuthDtos.*;
import mx.uv.eventos.auth.entity.Sesion;
import mx.uv.eventos.auth.entity.TokenSeguridad;
import mx.uv.eventos.auth.entity.Usuario;
import mx.uv.eventos.auth.repository.SesionRepository;
import mx.uv.eventos.auth.repository.TokenSeguridadRepository;
import mx.uv.eventos.auth.repository.UsuarioRepository;
import mx.uv.eventos.auth.repository.UsuarioRolRepository;
import mx.uv.eventos.common.api.ApiException;
import mx.uv.eventos.common.audit.AuditoriaService;
import mx.uv.eventos.common.mail.NotificacionService;
import mx.uv.eventos.common.security.AuthUserPrincipal;
import mx.uv.eventos.common.security.JwtService;
import mx.uv.eventos.common.security.PasswordPolicy;
import mx.uv.eventos.common.security.RateLimitService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final SesionRepository sesionRepository;
    private final TokenSeguridadRepository tokenSeguridadRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;
    private final NotificacionService notificacionService;
    private final RateLimitService rateLimitService;

    private final long sessionInactivityMinutes;
    private final long sessionMaxHours;
    private final long resetExpirationMinutes;
    private final String frontendUrl;
    private final boolean exposeDevLinks;

    public AuthService(
            UsuarioRepository usuarioRepository,
            UsuarioRolRepository usuarioRolRepository,
            SesionRepository sesionRepository,
            TokenSeguridadRepository tokenSeguridadRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuditoriaService auditoriaService,
            NotificacionService notificacionService,
            RateLimitService rateLimitService,
            @Value("${app.security.session-inactivity-minutes:30}") long sessionInactivityMinutes,
            @Value("${app.security.session-max-hours:8}") long sessionMaxHours,
            @Value("${app.security.reset-expiration-minutes:60}") long resetExpirationMinutes,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl,
            @Value("${app.expose-dev-links:true}") boolean exposeDevLinks
    ) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioRolRepository = usuarioRolRepository;
        this.sesionRepository = sesionRepository;
        this.tokenSeguridadRepository = tokenSeguridadRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditoriaService = auditoriaService;
        this.notificacionService = notificacionService;
        this.rateLimitService = rateLimitService;
        this.sessionInactivityMinutes = sessionInactivityMinutes;
        this.sessionMaxHours = sessionMaxHours;
        this.resetExpirationMinutes = resetExpirationMinutes;
        this.frontendUrl = frontendUrl;
        this.exposeDevLinks = exposeDevLinks;
    }

    @Transactional
    public LoginResponse login(LoginRequest request, String ipOrigen) {
        rateLimitService.verificar("login:" + ipOrigen, 15, 300);

        String correoNormalizado = request.correo().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado).orElse(null);

        // Respuesta neutral para evitar enumeración de usuarios (Manual §10 y §11.1)
        if (usuario == null || !usuario.isActivo()
                || !passwordEncoder.matches(request.contrasena(), usuario.getContrasena())) {
            auditoriaService.registrarEventoSeguridad(
                    usuario != null ? usuario.getIdUsuario() : null,
                    "LOGIN_FALLIDO",
                    "usuarios",
                    usuario != null ? usuario.getIdUsuario() : null,
                    "Intento de inicio de sesión rechazado desde IP " + ipOrigen
            );
            throw ApiException.unauthorized("CREDENCIALES_INVALIDAS",
                    "Correo institucional o contraseña incorrectos, o tu cuenta aún no se encuentra activa.");
        }

        Set<String> roles = obtenerRoles(usuario.getIdUsuario());
        if (roles.isEmpty()) {
            auditoriaService.registrarEventoSeguridad(usuario.getIdUsuario(), "LOGIN_SIN_ROL", "usuarios", usuario.getIdUsuario(),
                    "Usuario activo sin roles autorizados intentó iniciar sesión.");
            throw ApiException.forbidden("Tu cuenta no cuenta con permisos habilitados para acceder a la plataforma.");
        }

        String idSesion = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expiraEn = LocalDateTime.now().plusHours(sessionMaxHours);
        sesionRepository.save(new Sesion(idSesion, usuario.getIdUsuario(), expiraEn, ipOrigen));

        String token = jwtService.generarToken(usuario.getIdUsuario(), usuario.getCorreo(), idSesion, roles);

        auditoriaService.registrar(usuario.getIdUsuario(), "LOGIN_EXITOSO", "sesiones", usuario.getIdUsuario(),
                "Inicio de sesión exitoso con roles " + roles);

        return new LoginResponse(
                token,
                sessionInactivityMinutes,
                toDto(usuario, roles)
        );
    }

    @Transactional(readOnly = true)
    public UsuarioSesionDto obtenerUsuarioActual(AuthUserPrincipal principal) {
        Usuario usuario = usuarioRepository.findById(principal.getIdUsuario())
                .orElseThrow(() -> ApiException.unauthorized("NO_AUTENTICADO", "Tu sesión no es válida."));
        return toDto(usuario, obtenerRoles(usuario.getIdUsuario()));
    }

    @Transactional
    public void cerrarSesion(AuthUserPrincipal principal) {
        sesionRepository.findById(principal.getIdSesion()).ifPresent(sesion -> {
            sesion.setRevocada(true);
            sesionRepository.save(sesion);
        });
        auditoriaService.registrar(principal.getIdUsuario(), "LOGOUT", "sesiones", principal.getIdUsuario(),
                "Cierre de sesión voluntario.");
    }

    @Transactional
    public RecuperarContrasenaResponse solicitarRecuperacion(RecuperarContrasenaRequest request, String ipOrigen) {
        rateLimitService.verificar("reset:" + ipOrigen, 8, 600);

        String correo = request.correo().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo).orElse(null);
        String enlaceDev = null;

        if (usuario != null && usuario.isActivo()) {
            // Invalidar tokens anteriores no usados
            List<TokenSeguridad> pendientes = tokenSeguridadRepository
                    .findByIdUsuarioAndTipoAndUsadoEnIsNull(usuario.getIdUsuario(), TokenSeguridad.TIPO_RECUPERACION_CONTRASENA);
            LocalDateTime ahora = LocalDateTime.now();
            pendientes.forEach(t -> t.setUsadoEn(ahora));
            tokenSeguridadRepository.saveAll(pendientes);

            String tokenPlano = PasswordPolicy.generarTokenSeguro();
            String tokenHash = PasswordPolicy.sha256Hex(tokenPlano);
            tokenSeguridadRepository.save(new TokenSeguridad(
                    tokenHash,
                    TokenSeguridad.TIPO_RECUPERACION_CONTRASENA,
                    usuario.getIdUsuario(),
                    null,
                    ahora.plusMinutes(resetExpirationMinutes)
            ));

            String enlace = frontendUrl + "/recuperar-contrasena?token=" + tokenPlano;
            notificacionService.enviar(
                    usuario.getIdUsuario(),
                    usuario.getCorreo(),
                    "Restablecimiento de contraseña - Plataforma de Eventos Científicos",
                    "Hola " + usuario.getNombre() + ",\n\n"
                            + "Recibimos una solicitud para restablecer tu contraseña. "
                            + "Utiliza el siguiente enlace temporal (válido por " + resetExpirationMinutes + " minutos):\n"
                            + enlace + "\n\n"
                            + "Si no realizaste esta solicitud, puedes ignorar este mensaje."
            );

            auditoriaService.registrar(usuario.getIdUsuario(), "RECUPERACION_SOLICITADA", "tokens_seguridad",
                    usuario.getIdUsuario(), "Se generó enlace temporal de restablecimiento.");

            if (exposeDevLinks) {
                enlaceDev = enlace;
            }
        }

        // Nunca revelar si el correo existe o no (Manual §11.1)
        return new RecuperarContrasenaResponse(enlaceDev);
    }

    @Transactional
    public void restablecerContrasena(RestablecerContrasenaRequest request) {
        PasswordPolicy.validar(request.nuevaContrasena());

        String hash = PasswordPolicy.sha256Hex(request.token().trim());
        TokenSeguridad token = tokenSeguridadRepository
                .findByTokenHashAndTipo(hash, TokenSeguridad.TIPO_RECUPERACION_CONTRASENA)
                .orElseThrow(() -> ApiException.badRequest("TOKEN_INVALIDO",
                        "El enlace de restablecimiento no es válido o ya expiró."));

        if (!token.estaDisponible()) {
            throw ApiException.badRequest("TOKEN_EXPIRADO",
                    "El enlace de restablecimiento ya fue utilizado o ha expirado. Solicita uno nuevo.");
        }

        Usuario usuario = usuarioRepository.findById(token.getIdUsuario())
                .orElseThrow(() -> ApiException.notFound("La cuenta asociada no está disponible."));

        usuario.setContrasena(passwordEncoder.encode(request.nuevaContrasena()));
        usuarioRepository.save(usuario);

        token.setUsadoEn(LocalDateTime.now());
        tokenSeguridadRepository.save(token);

        // Revocar todas las sesiones previas tras cambio de contraseña
        List<Sesion> activas = sesionRepository.findByIdUsuarioAndRevocadaFalse(usuario.getIdUsuario());
        activas.forEach(s -> s.setRevocada(true));
        sesionRepository.saveAll(activas);

        auditoriaService.registrar(usuario.getIdUsuario(), "CONTRASENA_RESTABLECIDA", "usuarios",
                usuario.getIdUsuario(), "Contraseña actualizada mediante enlace temporal y sesiones previas revocadas.");
    }

    public Set<String> obtenerRoles(Integer idUsuario) {
        return usuarioRolRepository.findByIdIdUsuario(idUsuario).stream()
                .map(ur -> ur.getRol().getNombre())
                .collect(Collectors.toUnmodifiableSet());
    }

    private UsuarioSesionDto toDto(Usuario u, Set<String> roles) {
        return new UsuarioSesionDto(
                u.getIdUsuario(),
                u.getCorreo(),
                u.getNombre(),
                u.getApellidos(),
                u.getNombreCompleto(),
                u.getTelefono(),
                roles
        );
    }
}
