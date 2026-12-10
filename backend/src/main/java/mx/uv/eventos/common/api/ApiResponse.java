package mx.uv.eventos.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

/**
 * Formato estándar de respuestas y errores para toda la plataforma (RF-COM-07, RNF-MAN-03).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean exito,
        String mensaje,
        String codigo,
        T datos,
        Map<String, String> erroresCampos,
        Instant marcaTiempo
) {
    public static <T> ApiResponse<T> ok(String mensaje, T datos) {
        return new ApiResponse<>(true, mensaje, "OK", datos, null, Instant.now());
    }

    public static <T> ApiResponse<T> ok(T datos) {
        return ok("Operación realizada correctamente.", datos);
    }

    public static ApiResponse<Void> error(String codigo, String mensaje) {
        return new ApiResponse<>(false, mensaje, codigo, null, null, Instant.now());
    }

    public static ApiResponse<Void> errorValidacion(String mensaje, Map<String, String> erroresCampos) {
        return new ApiResponse<>(false, mensaje, "VALIDACION_FALLIDA", null, erroresCampos, Instant.now());
    }
}
