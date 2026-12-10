package mx.uv.eventos.catalog.repository;

import mx.uv.eventos.catalog.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    List<Categoria> findByActivaTrueOrderByIdCategoriaAsc();
}
