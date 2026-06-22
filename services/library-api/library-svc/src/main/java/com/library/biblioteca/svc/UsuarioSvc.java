package com.library.biblioteca.svc;

import com.library.biblioteca.svc.dto.UsuarioDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UsuarioSvc {

    Page<UsuarioDto> listarTodos(Pageable pageable);

    List<UsuarioDto> listarTodos();

    UsuarioDto obtenerPorId(Long id);

    UsuarioDto actualizar(Long id, UsuarioDto request);

    void eliminar(Long id);

    UsuarioDto cambiarEstado(Long id, boolean activo);
}
