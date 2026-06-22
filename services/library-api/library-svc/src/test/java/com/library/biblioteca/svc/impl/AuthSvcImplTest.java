package com.library.biblioteca.svc.impl;

import com.library.biblioteca.dao.model.Rol;
import com.library.biblioteca.dao.model.Usuario;
import com.library.biblioteca.dao.repository.UsuarioRepository;
import com.library.biblioteca.svc.JwtSvc;
import com.library.biblioteca.svc.dto.AuthDto;
import com.library.biblioteca.svc.exceptions.UsuarioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthSvcImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtSvc jwtSvc;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthSvcImpl authSvc;

    private AuthDto authDto;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        authDto = AuthDto.builder()
                .nombre("Juan Pérez")
                .email("juan@ejemplo.com")
                .password("password123")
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
    void testRegister() {
        when(usuarioRepository.existsByEmail(authDto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(authDto.getPassword())).thenReturn("$2a$10$hashedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(jwtSvc.generateToken(authDto.getEmail(), Rol.USER.name())).thenReturn("token123");

        AuthDto result = authSvc.register(authDto);

        assertNotNull(result);
        assertEquals("token123", result.getToken());
        assertEquals("Bearer", result.getTipo());
        assertEquals(Rol.USER.name(), result.getRol());
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
        verify(jwtSvc, times(1)).generateToken(authDto.getEmail(), Rol.USER.name());
    }

    @Test
    void testRegisterEmailDuplicado() {
        when(usuarioRepository.existsByEmail(authDto.getEmail())).thenReturn(true);

        assertThrows(UsuarioException.DuplicateException.class, () -> authSvc.register(authDto));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void testLogin() {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                authDto.getEmail(), authDto.getPassword(), null);
        Authentication authenticatedAuth = new UsernamePasswordAuthenticationToken(
                authDto.getEmail(), authDto.getPassword(), null);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authenticatedAuth);
        when(usuarioRepository.findByEmail(authDto.getEmail())).thenReturn(Optional.of(usuario));
        when(jwtSvc.generateToken(authDto.getEmail(), usuario.getRol().name())).thenReturn("token123");

        AuthDto result = authSvc.login(authDto);

        assertNotNull(result);
        assertEquals("token123", result.getToken());
        assertEquals("Bearer", result.getTipo());
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtSvc, times(1)).generateToken(authDto.getEmail(), usuario.getRol().name());
    }

    @Test
    void testLoginInvalido() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        assertThrows(BadCredentialsException.class, () -> authSvc.login(authDto));
    }

    @Test
    void testLoginUsuarioNoEncontrado() {
        Authentication authenticatedAuth = new UsernamePasswordAuthenticationToken(
                authDto.getEmail(), authDto.getPassword(), null);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authenticatedAuth);
        when(usuarioRepository.findByEmail(authDto.getEmail())).thenReturn(Optional.empty());

        assertThrows(UsuarioException.NotFoundException.class, () -> authSvc.login(authDto));
    }
}
