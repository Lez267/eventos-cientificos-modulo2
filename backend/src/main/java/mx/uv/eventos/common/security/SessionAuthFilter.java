package mx.uv.eventos.common.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.uv.eventos.auth.entity.Sesion;
import mx.uv.eventos.auth.entity.Usuario;
import mx.uv.eventos.auth.repository.SesionRepository;
import mx.uv.eventos.auth.repository.UsuarioRepository;
import mx.uv.eventos.auth.repository.UsuarioRolRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Filtro de autenticación que valida el JWT y la sesión en servidor:
 * - Verifica que la sesión no haya sido revocada (logout).
 * - Aplica expiración por inactividad de 30 minutos (RNF-SEG-05).
 * - Recarga roles reales desde la base de datos para impedir privilegios obsoletos.
 */
@Component
public class SessionAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final SesionRepository sesionRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final long inactivityMinutes;

    public SessionAuthFilter(
            JwtService jwtService,
            SesionRepository sesionRepository,
            UsuarioRepository usuarioRepository,
            UsuarioRolRepository usuarioRolRepository,
            @Value("${app.security.session-inactivity-minutes:30}") long inactivityMinutes
    ) {
        this.jwtService = jwtService;
        this.sesionRepository = sesionRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioRolRepository = usuarioRolRepository;
        this.inactivityMinutes = inactivityMinutes;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7).trim();
        try {
            Claims claims = jwtService.parseToken(token);
            String idSesion = claims.getId();
            Integer idUsuario = Integer.valueOf(claims.getSubject());

            Sesion sesion = sesionRepository.findById(idSesion).orElse(null);
            LocalDateTime ahora = LocalDateTime.now();

            if (sesion == null
                    || sesion.isRevocada()
                    || !sesion.getIdUsuario().equals(idUsuario)
                    || sesion.getExpiraEn().isBefore(ahora)
                    || sesion.getUltimoAcceso().plusMinutes(inactivityMinutes).isBefore(ahora)) {
                if (sesion != null && !sesion.isRevocada()) {
                    sesion.setRevocada(true);
                    sesionRepository.save(sesion);
                }
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            Usuario usuario = usuarioRepository.findById(idUsuario).orElse(null);
            if (usuario == null || !usuario.isActivo()) {
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            Set<String> roles = usuarioRolRepository.findByIdIdUsuario(idUsuario).stream()
                    .map(ur -> ur.getRol().getNombre())
                    .collect(Collectors.toUnmodifiableSet());

            if (roles.isEmpty()) {
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            sesion.setUltimoAcceso(ahora);
            sesionRepository.save(sesion);

            AuthUserPrincipal principal = new AuthUserPrincipal(
                    usuario.getIdUsuario(),
                    usuario.getCorreo(),
                    usuario.getNombreCompleto(),
                    idSesion,
                    roles
            );

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
