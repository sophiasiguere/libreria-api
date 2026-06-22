package com.library.biblioteca.svc;

import com.library.biblioteca.svc.dto.LibroDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LibroSvc {

    LibroDto crear(LibroDto request);

    LibroDto actualizar(Long id, LibroDto request);

    void eliminar(Long id);

    LibroDto obtenerPorId(Long id);

    LibroDto buscarPorIsbn(String isbn);

    Page<LibroDto> listar(String autor, String genero, Boolean disponible, Pageable pageable);

    LibroDto decreaseAvailable(Long id);

    LibroDto increaseAvailable(Long id);
}
