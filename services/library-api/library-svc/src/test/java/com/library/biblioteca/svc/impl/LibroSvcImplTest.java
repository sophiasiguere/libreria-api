package com.library.biblioteca.svc.impl;

import com.library.biblioteca.dao.model.Libro;
import com.library.biblioteca.dao.repository.LibroRepository;
import com.library.biblioteca.svc.dto.LibroDto;
import com.library.biblioteca.svc.exceptions.LibroException;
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

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LibroSvcImplTest {

    @Mock
    private LibroRepository libroRepository;

    @Mock
    private GlobalMapper globalMapper;

    @InjectMocks
    private LibroSvcImpl libroSvc;

    private LibroDto libroDto;
    private Libro libro;

    @BeforeEach
    void setUp() {
        libroDto = LibroDto.builder()
                .id(1L)
                .titulo("Don Quijote")
                .autor("Cervantes")
                .isbn("978-1234567890")
                .anioPublicacion(1605)
                .genero("Novela")
                .cantidadTotal(10)
                .cantidadDisponible(10)
                .build();

        libro = Libro.builder()
                .id(1L)
                .titulo("Don Quijote")
                .autor("Cervantes")
                .isbn("978-1234567890")
                .anioPublicacion(1605)
                .genero("Novela")
                .cantidadTotal(10)
                .cantidadDisponible(10)
                .build();
    }

    @Test
    void testCrear() {
        when(libroRepository.existsByIsbn(libroDto.getIsbn())).thenReturn(false);
        when(globalMapper.toLibroEntity(libroDto)).thenReturn(libro);
        when(libroRepository.save(any(Libro.class))).thenReturn(libro);
        when(globalMapper.toLibroDto(libro)).thenReturn(libroDto);

        LibroDto result = libroSvc.crear(libroDto);

        assertNotNull(result);
        assertEquals("Don Quijote", result.getTitulo());
        verify(libroRepository, times(1)).existsByIsbn(libroDto.getIsbn());
        verify(libroRepository, times(1)).save(any(Libro.class));
    }

    @Test
    void testCrearDuplicado() {
        when(libroRepository.existsByIsbn(libroDto.getIsbn())).thenReturn(true);

        assertThrows(LibroException.DuplicateException.class, () -> libroSvc.crear(libroDto));
        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void testObtenerPorId() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(globalMapper.toLibroDto(libro)).thenReturn(libroDto);

        LibroDto result = libroSvc.obtenerPorId(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(libroRepository, times(1)).findById(1L);
    }

    @Test
    void testObtenerPorIdNoEncontrado() {
        when(libroRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(LibroException.NotFoundException.class, () -> libroSvc.obtenerPorId(999L));
    }

    @Test
    void testBuscarPorIsbn() {
        when(libroRepository.findByIsbn("978-1234567890")).thenReturn(Optional.of(libro));
        when(globalMapper.toLibroDto(libro)).thenReturn(libroDto);

        LibroDto result = libroSvc.buscarPorIsbn("978-1234567890");

        assertNotNull(result);
        assertEquals("978-1234567890", result.getIsbn());
    }

    @Test
    void testListar() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Libro> page = new PageImpl<>(Arrays.asList(libro), pageable, 1);

        when(libroRepository.findAll(pageable)).thenReturn(page);
        when(globalMapper.toLibroDto(libro)).thenReturn(libroDto);

        Page<LibroDto> result = libroSvc.listar(null, null, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(libroRepository, times(1)).findAll(pageable);
    }

    @Test
    void testActualizar() {
        LibroDto updateDto = LibroDto.builder()
                .id(1L)
                .titulo("Don Quijote Actualizado")
                .autor("Cervantes")
                .isbn("978-1234567890")
                .build();

        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.save(any(Libro.class))).thenReturn(libro);
        when(globalMapper.toLibroDto(libro)).thenReturn(updateDto);

        LibroDto result = libroSvc.actualizar(1L, updateDto);

        assertNotNull(result);
        verify(libroRepository, times(1)).findById(1L);
        verify(libroRepository, times(1)).save(any(Libro.class));
    }

    @Test
    void testEliminar() {
        when(libroRepository.existsById(1L)).thenReturn(true);

        libroSvc.eliminar(1L);

        verify(libroRepository, times(1)).deleteById(1L);
    }
}
