package com.library.biblioteca.svc.mapper;

import com.library.biblioteca.dao.model.Libro;
import com.library.biblioteca.dao.model.Usuario;
import com.library.biblioteca.svc.dto.AuthDto;
import com.library.biblioteca.svc.dto.LibroDto;
import com.library.biblioteca.svc.dto.UsuarioDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GlobalMapper {

    // --- Libro ---

    LibroDto toLibroDto(Libro libro);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cantidadDisponible", source = "cantidadTotal")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Libro toLibroEntity(LibroDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cantidadDisponible", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateLibroEntity(LibroDto dto, @MappingTarget Libro libro);

    // --- Usuario ---

    @Mapping(target = "rol", expression = "java(usuario.getRol().name())")
    UsuarioDto toUsuarioDto(Usuario usuario);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rol", ignore = true)
    @Mapping(target = "activo", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Usuario toUsuarioEntity(AuthDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rol", ignore = true)
    @Mapping(target = "activo", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateUsuarioEntity(UsuarioDto dto, @MappingTarget Usuario usuario);
}
