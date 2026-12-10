package mx.uv.eventos.evaluadores.controller;

import jakarta.validation.Valid;
import mx.uv.eventos.common.api.ApiResponse;
import mx.uv.eventos.common.security.AuthUserPrincipal;
import mx.uv.eventos.evaluadores.dto.EvaluadorDtos.*;
import mx.uv.eventos.evaluadores.service.EvaluadorModuloService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/organizador")
@PreAuthorize("hasAnyRole('ORGANIZADOR', 'ADMINISTRADOR')")
public class OrganizadorEvaluadorController {

    private final EvaluadorModuloService evaluadorService;

    public OrganizadorEvaluadorController(EvaluadorModuloService evaluadorService) {
        this.evaluadorService = evaluadorService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardModulo2Dto>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(evaluadorService.obtenerDashboard()));
    }

    @GetMapping("/solicitudes")
    public ResponseEntity<ApiResponse<PaginaSolicitudesDto>> listarSolicitudes(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                evaluadorService.listarSolicitudes(estado, busqueda, categoriaId, pagina, tamano)));
    }

    @GetMapping("/solicitudes/{idSolicitud}")
    public ResponseEntity<ApiResponse<SolicitudDetalleDto>> detalleSolicitud(@PathVariable Integer idSolicitud) {
        return ResponseEntity.ok(ApiResponse.ok(evaluadorService.obtenerDetalleSolicitud(idSolicitud)));
    }

    @PostMapping("/solicitudes/{idSolicitud}/aprobar")
    public ResponseEntity<ApiResponse<DictamenResponse>> aprobarSolicitud(
            @PathVariable Integer idSolicitud,
            @Valid @RequestBody(required = false) DictamenSolicitudRequest request,
            @AuthenticationPrincipal AuthUserPrincipal principal
    ) {
        DictamenResponse resp = evaluadorService.aprobarSolicitud(idSolicitud, request, principal);
        return ResponseEntity.ok(ApiResponse.ok(
                "Solicitud aprobada correctamente. Se envió la invitación segura de confirmación al aspirante.",
                resp
        ));
    }

    @PostMapping("/solicitudes/{idSolicitud}/rechazar")
    public ResponseEntity<ApiResponse<DictamenResponse>> rechazarSolicitud(
            @PathVariable Integer idSolicitud,
            @Valid @RequestBody DictamenSolicitudRequest request,
            @AuthenticationPrincipal AuthUserPrincipal principal
    ) {
        DictamenResponse resp = evaluadorService.rechazarSolicitud(idSolicitud, request, principal);
        return ResponseEntity.ok(ApiResponse.ok(
                "Solicitud rechazada correctamente. Se notificó al aspirante por correo electrónico.",
                resp
        ));
    }

    @GetMapping("/evaluadores")
    public ResponseEntity<ApiResponse<List<EvaluadorPerfilDto>>> listarEvaluadores(
            @RequestParam(required = false) Boolean soloActivos
    ) {
        return ResponseEntity.ok(ApiResponse.ok(evaluadorService.listarEvaluadoresParaOrganizador(soloActivos)));
    }

    @PatchMapping("/evaluadores/{idEvaluador}/estado")
    public ResponseEntity<ApiResponse<EvaluadorPerfilDto>> actualizarEstadoEvaluador(
            @PathVariable Integer idEvaluador,
            @RequestBody Map<String, Boolean> body,
            @AuthenticationPrincipal AuthUserPrincipal principal
    ) {
        boolean activo = Boolean.TRUE.equals(body.get("activo"));
        EvaluadorPerfilDto dto = evaluadorService.cambiarEstadoEvaluador(idEvaluador, activo, principal);
        return ResponseEntity.ok(ApiResponse.ok(
                activo ? "Evaluador reactivado correctamente." : "Evaluador desactivado correctamente.",
                dto
        ));
    }

    @GetMapping("/auditoria")
    public ResponseEntity<ApiResponse<List<ActividadRecienteDto>>> listarAuditoria(
            @RequestParam(defaultValue = "50") int limite
    ) {
        return ResponseEntity.ok(ApiResponse.ok(evaluadorService.listarAuditoria(limite)));
    }
}
