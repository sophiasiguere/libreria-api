package com.library.biblioteca.svc.impl;

import com.library.biblioteca.dao.model.Rol;
import com.library.biblioteca.dao.model.Usuario;
import com.library.biblioteca.dao.repository.UsuarioRepository;
import com.library.biblioteca.svc.dto.UsuarioDto;
import com.library.biblioteca.svc.exceptions.UsuarioException;
import com.library.biblioteca.svc.mapper.GlobalMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioSvcImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private GlobalMapper globalMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioSvcImpl usuarioSvc;

    private UsuarioDto usuarioDto;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuarioDto = UsuarioDto.builder()
                .id(1L)
                .nombre("Juan Pérez")
                .email("juan@ejemplo.com")
                .password("password123")
                .rol(Rol.USER.name())
                .activo(true)
                .build();

        usuario = Usuario.builder()
                .id(1L)
                .nombre("Juan Pérez")
                .email("juan@ejemplo.com")
                .password("$2a$10$hashedPassword")
                .rol(Rol.USER)
                .activo(true)
                .build();
    }

    @Test
    void testObtenerPorId() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(globalMapper.toUsuarioDto(usuario)).thenReturn(usuarioDto);

        UsuarioDto result = usuarioSvc.obtenerPorId(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("juan@ejemplo.com", result.getEmail());
    }

    @Test
    void testObtenerPorIdNoEncontrado() {
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(UsuarioException.NotFoundException.class, () -> usuarioSvc.obtenerPorId(999L));
    }

    @Test
    void testActualizar() {
        UsuarioDto updateDto = UsuarioDto.builder()
                .id(1L)
                .nombre("Juan Actualizado")
                .email("juan@ejemplo.com")
                .password("newPassword123")
                .rol(String.valueOf(Rol.USER))
                .activo(true)
                .build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode(updateDto.getPassword())).thenReturn("$2a$10$newHashedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(globalMapper.toUsuarioDto(usuario)).thenReturn(updateDto);

        UsuarioDto result = usuarioSvc.actualizar(1L, updateDto);

        assertNotNull(result);
        verify(usuarioRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void testEliminar() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        usuarioSvc.eliminar(1L);

        verify(usuarioRepository, times(1)).deleteById(1L);
    }

    @Test
    void testCambiarEstado() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        usuarioSvc.cambiarEstado(1L, false);

        verify(usuarioRepository, times(1)).findById(1L);
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void testListarTodos() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Usuario> page = new PageImpl<>(Arrays.asList(usuario), pageable, 1);

        when(usuarioRepository.findAll(pageable)).thenReturn(page);
        when(globalMapper.toUsuarioDto(usuario)).thenReturn(usuarioDto);

        Page<UsuarioDto> result = usuarioSvc.listarTodos(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(usuarioRepository, times(1)).findAll(pageable);
    }
}
