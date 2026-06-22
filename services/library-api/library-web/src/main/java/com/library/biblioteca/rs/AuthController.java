package com.library.biblioteca.rs;

import com.library.biblioteca.svc.AuthSvc;
import com.library.biblioteca.svc.dto.AuthDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Endpoints de registro y login")
public class AuthController {

    private final AuthSvc authSvc;

    public AuthController(AuthSvc authSvc) {
        this.authSvc = authSvc;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario", description = "Crea un nuevo usuario con rol USER")
    public ResponseEntity<AuthDto> register(@Valid @RequestBody AuthDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authSvc.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica un usuario y retorna un JWT")
    public ResponseEntity<AuthDto> login(@Valid @RequestBody AuthDto request) {
        return ResponseEntity.ok(authSvc.login(request));
    }
}
