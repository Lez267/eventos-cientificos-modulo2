package mx.uv.eventos.evaluadores.controller;

import mx.uv.eventos.common.api.ApiResponse;
import mx.uv.eventos.evaluadores.dto.EvaluadorDtos.EvaluadorIntegracionDto;
import mx.uv.eventos.evaluadores.service.EvaluadorModuloService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Contrato de interoperabilidad para el Módulo 3: Asignación y Evaluación (RF-EVA-11).
 * Expone únicamente evaluadores autorizados y activos con institución, categorías y disponibilidad sin duplicar registros.
 */
@RestController
@RequestMapping("/api/v1/integracion/evaluadores")
@PreAuthorize("hasAnyRole('ORGANIZADOR', 'ADMINISTRADOR')")
public class IntegracionEvaluadorController {

    private final EvaluadorModuloService evaluadorService;

    public IntegracionEvaluadorController(EvaluadorModuloService evaluadorService) {
        this.evaluadorService = evaluadorService;
    }

    @GetMapping("/autorizados")
    public ResponseEntity<ApiResponse<List<EvaluadorIntegracionDto>>> listarAutorizados(
            @RequestParam(required = false) Integer categoriaId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(evaluadorService.listarEvaluadoresParaModulo3(categoriaId)));
    }
}
