package mx.uv.eventos.evaluadores.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import mx.uv.eventos.common.api.ApiResponse;
import mx.uv.eventos.evaluadores.dto.EvaluadorDtos.*;
import mx.uv.eventos.evaluadores.service.EvaluadorModuloService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public/evaluadores")
public class PublicEvaluadorController {

    private final EvaluadorModuloService evaluadorService;

    public PublicEvaluadorController(EvaluadorModuloService evaluadorService) {
        this.evaluadorService = evaluadorService;
    }

    @PostMapping("/solicitudes")
    public ResponseEntity<ApiResponse<RegistroSolicitudResponse>> registrarSolicitud(
            @Valid @RequestBody RegistroSolicitudRequest request,
            HttpServletRequest httpRequest
    ) {
        RegistroSolicitudResponse resp = evaluadorService.registrarSolicitud(request, extraerIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Tu registro se recibió correctamente. El organizador revisará la información.", resp));
    }

    @PostMapping("/estado")
    public ResponseEntity<ApiResponse<EstadoSolicitudDto>> consultarEstado(
            @Valid @RequestBody ConsultaEstadoRequest request,
            HttpServletRequest httpRequest
    ) {
        EstadoSolicitudDto estado = evaluadorService.consultarEstado(request, extraerIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.ok("Estado de solicitud consultado correctamente.", estado));
    }

    @GetMapping("/invitaciones/{token}")
    public ResponseEntity<ApiResponse<InvitacionInfoDto>> consultarInvitacion(@PathVariable String token) {
        return ResponseEntity.ok(ApiResponse.ok(evaluadorService.obtenerInfoInvitacion(token)));
    }

    @PostMapping("/invitaciones/confirmar")
    public ResponseEntity<ApiResponse<ActivacionResponse>> confirmarInvitacion(
            @Valid @RequestBody ConfirmarInvitacionRequest request
    ) {
        ActivacionResponse resp = evaluadorService.confirmarInvitacion(request);
        return ResponseEntity.ok(ApiResponse.ok(
                "Tu cuenta de evaluador fue confirmada y habilitada correctamente. Ya puedes iniciar sesión.",
                resp
        ));
    }

    @PostMapping("/invitaciones/declinar")
    public ResponseEntity<ApiResponse<Void>> declinarInvitacion(
            @Valid @RequestBody DeclinarInvitacionRequest request
    ) {
        evaluadorService.declinarInvitacion(request);
        return ResponseEntity.ok(ApiResponse.ok("Se registró tu respuesta. Gracias por notificarnos.", null));
    }

    private String extraerIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
