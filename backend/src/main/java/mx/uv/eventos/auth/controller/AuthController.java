package mx.uv.eventos.auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import mx.uv.eventos.auth.dto.AuthDtos.*;
import mx.uv.eventos.auth.service.AuthService;
import mx.uv.eventos.common.api.ApiResponse;
import mx.uv.eventos.common.security.AuthUserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = extraerIp(httpRequest);
        LoginResponse response = authService.login(request, ip);
        return ResponseEntity.ok(ApiResponse.ok("Inicio de sesión exitoso.", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UsuarioSesionDto>> me(@AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(authService.obtenerUsuarioActual(principal)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal AuthUserPrincipal principal) {
        authService.cerrarSesion(principal);
        return ResponseEntity.ok(ApiResponse.ok("Sesión cerrada correctamente.", null));
    }

    @PostMapping("/recuperar-contrasena")
    public ResponseEntity<ApiResponse<RecuperarContrasenaResponse>> solicitarRecuperacion(
            @Valid @RequestBody RecuperarContrasenaRequest request,
            HttpServletRequest httpRequest
    ) {
        RecuperarContrasenaResponse resp = authService.solicitarRecuperacion(request, extraerIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok(
                "Si el correo institucional está registrado y activo, recibirás un enlace temporal para restablecer tu contraseña.",
                resp
        ));
    }

    @PostMapping("/restablecer-contrasena")
    public ResponseEntity<ApiResponse<Void>> restablecerContrasena(
            @Valid @RequestBody RestablecerContrasenaRequest request
    ) {
        authService.restablecerContrasena(request);
        return ResponseEntity.ok(ApiResponse.ok("Tu contraseña se actualizó correctamente. Ya puedes iniciar sesión.", null));
    }

    private String extraerIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
