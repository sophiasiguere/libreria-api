package com.library.biblioteca.svc.impl;

import com.library.biblioteca.dao.model.Rol;
import com.library.biblioteca.dao.model.Usuario;
import com.library.biblioteca.dao.repository.UsuarioRepository;
import com.library.biblioteca.svc.JwtSvc;
import com.library.biblioteca.svc.AuthSvc;
import com.library.biblioteca.svc.dto.AuthDto;
import com.library.biblioteca.svc.exceptions.UsuarioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthSvcImpl implements AuthSvc {

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtSvc jwtSvc;
    @Autowired
    private AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthDto register(AuthDto request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new UsuarioException.DuplicateException("El email ya está registrado: " + request.getEmail());
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(Rol.USER);

        usuarioRepository.save(usuario);

        String token = jwtSvc.generateToken(usuario.getEmail(), usuario.getRol().name());

        AuthDto response = new AuthDto();
        response.setToken(token);
        response.setTipo("Bearer");
        response.setEmail(usuario.getEmail());
        response.setRol(usuario.getRol().name());
        return response;
    }

    @Override
    public AuthDto login(AuthDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsuarioException.NotFoundException("Usuario no encontrado: " + request.getEmail()));

        String token = jwtSvc.generateToken(usuario.getEmail(), usuario.getRol().name());

        AuthDto response = new AuthDto();
        response.setToken(token);
        response.setTipo("Bearer");
        response.setEmail(usuario.getEmail());
        response.setRol(usuario.getRol().name());
        return response;
    }
}
