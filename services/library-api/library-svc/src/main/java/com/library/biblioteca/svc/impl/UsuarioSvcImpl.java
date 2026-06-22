package com.library.biblioteca.svc.impl;

import com.library.biblioteca.dao.model.Usuario;
import com.library.biblioteca.dao.repository.UsuarioRepository;
import com.library.biblioteca.svc.UsuarioSvc;
import com.library.biblioteca.svc.dto.UsuarioDto;
import com.library.biblioteca.svc.exceptions.UsuarioException;
import com.library.biblioteca.svc.mapper.GlobalMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioSvcImpl implements UsuarioSvc {

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private GlobalMapper globalMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Page<UsuarioDto> listarTodos(Pageable pageable) {
        return usuarioRepository.findAll(pageable)
                .map(globalMapper::toUsuarioDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDto> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(globalMapper::toUsuarioDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDto obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .map(globalMapper::toUsuarioDto)
                .orElseThrow(() -> new UsuarioException.NotFoundException("Usuario no encontrado con id: " + id));
    }

    @Override
    @Transactional
    public UsuarioDto actualizar(Long id, UsuarioDto request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioException.NotFoundException("Usuario no encontrado con id: " + id));

        if (request.getEmail() != null && !request.getEmail().equals(usuario.getEmail())) {
            if (usuarioRepository.existsByEmail(request.getEmail())) {
                throw new UsuarioException.DuplicateException("El email ya está en uso: " + request.getEmail());
            }
            usuario.setEmail(request.getEmail());
        }

        if (request.getNombre() != null) {
            usuario.setNombre(request.getNombre());
        }

        if (request.getPassword() != null) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return globalMapper.toUsuarioDto(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioException.NotFoundException("Usuario no encontrado con id: " + id));
        usuarioRepository.deleteById(usuario.getId());
    }

    @Override
    @Transactional
    public UsuarioDto cambiarEstado(Long id, boolean activo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioException.NotFoundException("Usuario no encontrado con id: " + id));
        usuario.setActivo(activo);
        return globalMapper.toUsuarioDto(usuarioRepository.save(usuario));
    }
}
