package mx.uv.eventos.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import mx.uv.eventos.common.api.ApiResponse;
import mx.uv.eventos.common.audit.AuditoriaService;
import mx.uv.eventos.common.security.AuthUserPrincipal;
import mx.uv.eventos.common.security.SessionAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final SessionAuthFilter sessionAuthFilter;
    private final ObjectMapper objectMapper;
    private final AuditoriaService auditoriaService;
    private final String corsAllowedOrigins;

    public SecurityConfig(
            SessionAuthFilter sessionAuthFilter,
            ObjectMapper objectMapper,
            AuditoriaService auditoriaService,
            @Value("${app.cors-allowed-origins:http://localhost:5173}") String corsAllowedOrigins
    ) {
        this.sessionAuthFilter = sessionAuthFilter;
        this.objectMapper = objectMapper;
        this.auditoriaService = auditoriaService;
        this.corsAllowedOrigins = corsAllowedOrigins;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers
                        .frameOptions(fo -> fo.deny())
                        .contentTypeOptions(Customizer.withDefaults())
                        .referrerPolicy(rp -> rp.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                )
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            objectMapper.writeValue(response.getWriter(),
                                    ApiResponse.error("NO_AUTENTICADO",
                                            "Tu sesión no es válida o ha expirado. Inicia sesión para continuar."));
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                            Integer idUsuario = (auth != null && auth.getPrincipal() instanceof AuthUserPrincipal p)
                                    ? p.getIdUsuario() : null;
                            auditoriaService.registrarEventoSeguridad(idUsuario, "ACCESO_DENEGADO", "seguridad", null,
                                    "Intento no autorizado a " + request.getMethod() + " " + request.getRequestURI());
                            response.setStatus(403);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            objectMapper.writeValue(response.getWriter(),
                                    ApiResponse.error("SIN_PERMISO", "No tienes autorización para realizar esta acción."));
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/api/v1/public/**",
                                "/api/v1/auth/login",
                                "/api/v1/auth/recuperar-contrasena",
                                "/api/v1/auth/restablecer-contrasena",
                                "/api/v1/openapi/**",
                                "/api/v1/docs/**",
                                "/swagger-ui/**",
                                "/actuator/health"
                        ).permitAll()
                        .requestMatchers("/api/v1/organizador/**").hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")
                        .requestMatchers("/api/v1/evaluador/**").hasRole("EVALUADOR")
                        .requestMatchers("/api/v1/integracion/**").hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(sessionAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = Arrays.stream(corsAllowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        config.setAllowedOriginPatterns(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("Content-Disposition"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
