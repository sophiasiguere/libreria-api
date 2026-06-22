package com.library.biblioteca.rs;

import com.library.biblioteca.svc.UsuarioSvc;
import com.library.biblioteca.svc.dto.UsuarioDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios - Solo ADMIN")
public class UsuarioController {

    private final UsuarioSvc usuarioSvc;

    public UsuarioController(UsuarioSvc usuarioSvc) {
        this.usuarioSvc = usuarioSvc;
    }

    @GetMapping
    @Operation(summary = "Listar todos los usuarios")
    public ResponseEntity<List<UsuarioDto>> listarTodos() {
        return ResponseEntity.ok(usuarioSvc.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID")
    public ResponseEntity<UsuarioDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioSvc.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario")
    public ResponseEntity<UsuarioDto> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody UsuarioDto request) {
        return ResponseEntity.ok(usuarioSvc.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioSvc.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar usuario")
    public ResponseEntity<UsuarioDto> activar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioSvc.cambiarEstado(id, true));
    }

    @PatchMapping("/{id}/inactivar")
    @Operation(summary = "Inactivar usuario")
    public ResponseEntity<UsuarioDto> inactivar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioSvc.cambiarEstado(id, false));
    }
}
