package mx.uv.eventos.catalog.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Catálogos oficiales según Manual de Diseño v1.0 (§9.2):
 * Categorías: Kids, Junior, Media superior, Superior.
 * Áreas: CE, CI, DS, SA, SP, TI.
 */
public final class CatalogoDtos {

    public static final Set<String> AREAS_VALIDAS = Set.of("CE", "CI", "DS", "SA", "SP", "TI");

    public static final List<AreaDto> AREAS_OFICIALES = List.of(
            new AreaDto("CE", "Ciencias Exactas"),
            new AreaDto("CI", "Ciencias de la Ingeniería"),
            new AreaDto("DS", "Desarrollo Sustentable"),
            new AreaDto("SA", "Salud y Alimentación"),
            new AreaDto("SP", "Sociales y Políticas"),
            new AreaDto("TI", "Tecnologías de la Información")
    );

    private CatalogoDtos() {
    }

    public record AreaDto(String codigo, String nombre) {
    }

    public record CategoriaDto(Integer idCategoria, String nombre, String descripcion) {
    }

    public record EventoDto(
            Integer idEvento,
            String nombre,
            String descripcion,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            LocalDate fechaInicioRegistro,
            LocalDate fechaFinRegistro,
            String estado,
            boolean registroAbierto
    ) {
    }
}
