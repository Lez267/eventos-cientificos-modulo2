package mx.uv.eventos.evaluadores.controller;

import jakarta.validation.Valid;
import mx.uv.eventos.common.api.ApiResponse;
import mx.uv.eventos.common.mail.Notificacion;
import mx.uv.eventos.common.security.AuthUserPrincipal;
import mx.uv.eventos.evaluadores.dto.EvaluadorDtos.*;
import mx.uv.eventos.evaluadores.service.EvaluadorModuloService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Panel privado del evaluador autorizado (RF-EVA-04, RF-EVA-10).
 * Todas las operaciones toman la identidad exclusivamente del usuario autenticado (prevención de IDOR).
 */
@RestController
@RequestMapping("/api/v1/evaluador")
@PreAuthorize("hasRole('EVALUADOR')")
public class EvaluadorPanelController {

    private final EvaluadorModuloService evaluadorService;

    public EvaluadorPanelController(EvaluadorModuloService evaluadorService) {
        this.evaluadorService = evaluadorService;
    }

    @GetMapping("/perfil")
    public ResponseEntity<ApiResponse<EvaluadorPerfilDto>> miPerfil(@AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(evaluadorService.obtenerMiPerfil(principal)));
    }

    @PutMapping("/preferencias")
    public ResponseEntity<ApiResponse<EvaluadorPerfilDto>> actualizarPreferencias(
            @Valid @RequestBody ActualizarPreferenciasRequest request,
            @AuthenticationPrincipal AuthUserPrincipal principal
    ) {
        EvaluadorPerfilDto actualizado = evaluadorService.actualizarMisPreferencias(request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Tus preferencias y disponibilidad se guardaron correctamente.", actualizado));
    }

    @GetMapping("/notificaciones")
    public ResponseEntity<ApiResponse<List<Notificacion>>> misNotificaciones(
            @AuthenticationPrincipal AuthUserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(evaluadorService.listarMisNotificaciones(principal)));
    }

    @PatchMapping("/notificaciones/{idNotificacion}/leida")
    public ResponseEntity<ApiResponse<Void>> marcarLeida(
            @PathVariable Integer idNotificacion,
            @AuthenticationPrincipal AuthUserPrincipal principal
    ) {
        evaluadorService.marcarNotificacionLeida(idNotificacion, principal);
        return ResponseEntity.ok(ApiResponse.ok("Notificación marcada como leída.", null));
    }
}
