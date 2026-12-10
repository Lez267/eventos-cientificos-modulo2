package mx.uv.eventos.catalog.controller;

import mx.uv.eventos.catalog.dto.CatalogoDtos.*;
import mx.uv.eventos.catalog.entity.Evento;
import mx.uv.eventos.catalog.repository.CategoriaRepository;
import mx.uv.eventos.catalog.repository.EventoRepository;
import mx.uv.eventos.common.api.ApiException;
import mx.uv.eventos.common.api.ApiResponse;
import mx.uv.eventos.common.security.CaptchaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/public")
public class CatalogoController {

    private final EventoRepository eventoRepository;
    private final CategoriaRepository categoriaRepository;
    private final CaptchaService captchaService;

    public CatalogoController(
            EventoRepository eventoRepository,
            CategoriaRepository categoriaRepository,
            CaptchaService captchaService
    ) {
        this.eventoRepository = eventoRepository;
        this.categoriaRepository = categoriaRepository;
        this.captchaService = captchaService;
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "servicio", "plataforma-eventos-modulo2",
                "estado", "OPERATIVO"
        )));
    }

    @GetMapping("/evento")
    public ResponseEntity<ApiResponse<EventoDto>> obtenerEventoActual() {
        Evento evento = eventoRepository.findFirstByOrderByIdEventoDesc()
                .orElseThrow(() -> ApiException.notFound("No hay un evento configurado actualmente."));

        EventoDto dto = new EventoDto(
                evento.getIdEvento(),
                evento.getNombre(),
                evento.getDescripcion(),
                evento.getFechaInicio(),
                evento.getFechaFin(),
                evento.getFechaInicioRegistro(),
                evento.getFechaFinRegistro(),
                evento.getEstado(),
                evento.registroAbiertoHoy()
        );
        return ResponseEntity.ok(ApiResponse.ok(dto));
    }

    @GetMapping("/categorias")
    public ResponseEntity<ApiResponse<List<CategoriaDto>>> listarCategorias() {
        List<CategoriaDto> lista = categoriaRepository.findByActivaTrueOrderByIdCategoriaAsc().stream()
                .map(c -> new CategoriaDto(c.getIdCategoria(), c.getNombre(), c.getDescripcion()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(lista));
    }

    @GetMapping("/areas")
    public ResponseEntity<ApiResponse<List<AreaDto>>> listarAreas() {
        return ResponseEntity.ok(ApiResponse.ok(mx.uv.eventos.catalog.dto.CatalogoDtos.AREAS_OFICIALES));
    }

    @GetMapping("/captcha")
    public ResponseEntity<ApiResponse<CaptchaService.CaptchaChallenge>> generarCaptcha() {
        return ResponseEntity.ok(ApiResponse.ok(captchaService.generar()));
    }
}
