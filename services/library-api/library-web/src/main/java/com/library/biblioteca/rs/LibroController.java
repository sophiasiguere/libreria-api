package com.library.biblioteca.rs;

import com.library.biblioteca.svc.LibroSvc;
import com.library.biblioteca.svc.dto.LibroDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/libros")
@Tag(name = "Libros", description = "CRUD y consulta de libros")
public class LibroController {

    private final LibroSvc libroSvc;

    public LibroController(LibroSvc libroSvc) {
        this.libroSvc = libroSvc;
    }

    @PostMapping
    @Operation(summary = "Crear libro", description = "Solo ADMIN")
    public ResponseEntity<LibroDto> crear(@Valid @RequestBody LibroDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroSvc.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar libro", description = "Solo ADMIN")
    public ResponseEntity<LibroDto> actualizar(@PathVariable Long id,
                                                     @Valid @RequestBody LibroDto request) {
        return ResponseEntity.ok(libroSvc.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar libro", description = "Solo ADMIN")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        libroSvc.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener libro por ID")
    public ResponseEntity<LibroDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(libroSvc.obtenerPorId(id));
    }

    @GetMapping("/isbn/{isbn}")
    @Operation(summary = "Buscar libro por ISBN")
    public ResponseEntity<LibroDto> buscarPorIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(libroSvc.buscarPorIsbn(isbn));
    }

    @GetMapping
    @Operation(summary = "Listar libros con filtros y paginación")
    public ResponseEntity<Page<LibroDto>> listar(
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) Boolean disponible,
            @PageableDefault(size = 10, sort = "titulo") Pageable pageable) {
        return ResponseEntity.ok(libroSvc.listar(autor, genero, disponible, pageable));
    }

    @PostMapping("/internal/{id}/decrease-available")
    @Operation(summary = "Disminuir cantidad disponible (interno)")
    public ResponseEntity<LibroDto> decreaseAvailable(@PathVariable Long id) {
        return ResponseEntity.ok(libroSvc.decreaseAvailable(id));
    }
}
