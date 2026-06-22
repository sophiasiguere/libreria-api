package com.library.biblioteca.application.service;

import com.library.biblioteca.domain.exception.RecursoNoEncontradoException;
import com.library.biblioteca.domain.model.Libro;
import com.library.biblioteca.domain.repository.LibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests para los métodos de incrementar/decrementar copias en LibroService.
 * Estos métodos son llamados por el Kafka Listener cuando se procesan eventos.
 */
@ExtendWith(MockitoExtension.class)
class LibroServiceKafkaTest {

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private LibroService libroService;

    private Libro libro;

    @BeforeEach
    void setUp() {
        libro = new Libro(
            1L,
            "El Quijote",
            "Miguel de Cervantes",
            "978-84-000-0000-1",
            1605,
            "Novela",
            10, // cantidad total
            8,  // cantidad disponible
            null,
            null
        );
    }

    // ========== TESTS: Decrementar Copias ==========

    @Test
    void testDecrementarCopias_ShouldReduceAvailableCount() {
        // Given
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        // When
        libroService.decrementarCopias(1L);

        // Then
        assertEquals(7, libro.getCantidadDisponible());
        verify(libroRepository, times(1)).save(libro);
    }

    @Test
    void testDecrementarCopias_WhenBookNotFound_ShouldThrowException() {
        // Given
        when(libroRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(
            RecursoNoEncontradoException.class,
            () -> libroService.decrementarCopias(999L),
            "Debería lanzar excepción cuando libro no existe"
        );
        verify(libroRepository, never()).save(any());
    }

    @Test
    void testDecrementarCopias_WhenNoCopiesAvailable_ShouldThrowException() {
        // Given
        libro.setCantidadDisponible(0);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        // When & Then
        assertThrows(
            IllegalStateException.class,
            () -> libroService.decrementarCopias(1L),
            "Debería lanzar excepción cuando no hay copias disponibles"
        );
        verify(libroRepository, never()).save(any());
    }

    @Test
    void testDecrementarCopias_FromMaxToZero_ShouldWork() {
        // Given
        libro.setCantidadDisponible(1);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        // When
        libroService.decrementarCopias(1L);

        // Then
        assertEquals(0, libro.getCantidadDisponible());
        verify(libroRepository, times(1)).save(libro);
    }

    // ========== TESTS: Incrementar Copias ==========

    @Test
    void testIncrementarCopias_ShouldIncreaseAvailableCount() {
        // Given
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        // When
        libroService.incrementarCopias(1L);

        // Then
        assertEquals(9, libro.getCantidadDisponible());
        verify(libroRepository, times(1)).save(libro);
    }

    @Test
    void testIncrementarCopias_WhenBookNotFound_ShouldThrowException() {
        // Given
        when(libroRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(
            RecursoNoEncontradoException.class,
            () -> libroService.incrementarCopias(999L),
            "Debería lanzar excepción cuando libro no existe"
        );
        verify(libroRepository, never()).save(any());
    }

    @Test
    void testIncrementarCopias_WhenReachesTotal_ShouldThrowException() {
        // Given
        libro.setCantidadDisponible(10); // Ya en máximo
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        // When & Then
        assertThrows(
            IllegalStateException.class,
            () -> libroService.incrementarCopias(1L),
            "Debería lanzar excepción cuando cantidad disponible == cantidad total"
        );
        verify(libroRepository, never()).save(any());
    }

    @Test
    void testIncrementarCopias_FromZeroToOne_ShouldWork() {
        // Given
        libro.setCantidadDisponible(0);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        // When
        libroService.incrementarCopias(1L);

        // Then
        assertEquals(1, libro.getCantidadDisponible());
        verify(libroRepository, times(1)).save(libro);
    }

    // ========== INTEGRATION SCENARIO ==========

    @Test
    void testCompleteFlow_CreateAndReturnLoan() {
        // Given
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        int initialCopies = libro.getCantidadDisponible();

        // When: Loan created (decrement)
        libroService.decrementarCopias(1L);
        int copiesAfterLoan = libro.getCantidadDisponible();

        // And: Loan returned (increment)
        libroService.incrementarCopias(1L);
        int copiesAfterReturn = libro.getCantidadDisponible();

        // Then
        assertEquals(initialCopies - 1, copiesAfterLoan);
        assertEquals(initialCopies, copiesAfterReturn);
        verify(libroRepository, times(2)).save(libro);
    }
}
