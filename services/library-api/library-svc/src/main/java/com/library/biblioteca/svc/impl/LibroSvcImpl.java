package com.library.biblioteca.svc.impl;

import com.library.biblioteca.dao.model.Libro;
import com.library.biblioteca.dao.repository.LibroRepository;
import com.library.biblioteca.svc.LibroSvc;
import com.library.biblioteca.svc.dto.LibroDto;
import com.library.biblioteca.svc.exceptions.LibroException;
import com.library.biblioteca.svc.mapper.GlobalMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LibroSvcImpl implements LibroSvc {

    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private GlobalMapper globalMapper;

    @Override
    @Transactional
    public LibroDto crear(LibroDto request) {
        if (libroRepository.existsByIsbn(request.getIsbn())) {
            throw new LibroException.DuplicateException("Ya existe un libro con ISBN: " + request.getIsbn());
        }
        Libro libro = globalMapper.toLibroEntity(request);
        return globalMapper.toLibroDto(libroRepository.save(libro));
    }

    @Override
    @Transactional
    public LibroDto actualizar(Long id, LibroDto request) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new LibroException.NotFoundException("Libro no encontrado con id: " + id));

        libroRepository.findByIsbn(request.getIsbn())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new LibroException.DuplicateException("Ya existe otro libro con ISBN: " + request.getIsbn());
                });

        return globalMapper.toLibroDto(libroRepository.save(libro));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!libroRepository.existsById(id)) {
            throw new LibroException.NotFoundException("Libro no encontrado con id: " + id);
        }
        libroRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public LibroDto obtenerPorId(Long id) {
        return libroRepository.findById(id)
                .map(globalMapper::toLibroDto)
                .orElseThrow(() -> new LibroException.NotFoundException("Libro no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public LibroDto buscarPorIsbn(String isbn) {
        return libroRepository.findByIsbn(isbn)
                .map(globalMapper::toLibroDto)
                .orElseThrow(() -> new LibroException.NotFoundException("Libro no encontrado con ISBN: " + isbn));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LibroDto> listar(String autor, String genero, Boolean disponible, Pageable pageable) {
        if (autor == null && genero == null && disponible == null) {
            return libroRepository.findAll(pageable).map(globalMapper::toLibroDto);
        }
        return libroRepository.buscarConFiltros(autor, genero, disponible, pageable)
                .map(globalMapper::toLibroDto);
    }

    @Override
    @Transactional
    public LibroDto decreaseAvailable(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new LibroException.NotFoundException("Libro no encontrado con id: " + id));

        if (libro.getCantidadDisponible() > 0) {
            libro.setCantidadDisponible(libro.getCantidadDisponible() - 1);
        }

        return globalMapper.toLibroDto(libroRepository.save(libro));
    }

    @Override
    @Transactional
    public LibroDto increaseAvailable(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new LibroException.NotFoundException("Libro no encontrado con id: " + id));

        if (libro.getCantidadDisponible() < libro.getCantidadTotal()) {
            libro.setCantidadDisponible(libro.getCantidadDisponible() + 1);
        }

        return globalMapper.toLibroDto(libroRepository.save(libro));
    }
}
