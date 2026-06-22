package com.library.biblioteca.dao.repository;

import com.library.biblioteca.dao.model.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    Optional<Libro> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    @Query("SELECT l FROM Libro l WHERE "
            + "(:autor IS NULL OR LOWER(l.autor) LIKE LOWER(CONCAT('%', :autor, '%'))) AND "
            + "(:genero IS NULL OR LOWER(l.genero) = LOWER(:genero)) AND "
            + "(:disponible IS NULL OR (:disponible = true AND l.cantidadDisponible > 0) OR (:disponible = false AND l.cantidadDisponible = 0))")
    Page<Libro> buscarConFiltros(
            @Param("autor") String autor,
            @Param("genero") String genero,
            @Param("disponible") Boolean disponible,
            Pageable pageable);
}
