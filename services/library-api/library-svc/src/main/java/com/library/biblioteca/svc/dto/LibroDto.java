package com.library.biblioteca.svc.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class LibroDto {

    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 255, message = "El título no puede exceder 255 caracteres")
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")
    @Size(max = 150, message = "El autor no puede exceder 150 caracteres")
    private String autor;

    @NotBlank(message = "El ISBN es obligatorio")
    @Size(max = 20, message = "El ISBN no puede exceder 20 caracteres")
    private String isbn;

    @NotNull(message = "El año de publicación es obligatorio")
    @Positive(message = "El año de publicación debe ser positivo")
    private Integer anioPublicacion;

    @NotBlank(message = "El género es obligatorio")
    @Size(max = 50, message = "El género no puede exceder 50 caracteres")
    private String genero;

    @NotNull(message = "La cantidad total es obligatoria")
    @Positive(message = "La cantidad total debe ser positiva")
    private Integer cantidadTotal;

    private Integer cantidadDisponible;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LibroDto() {}

    public LibroDto(Long id, String titulo, String autor, String isbn, Integer anioPublicacion, String genero, Integer cantidadTotal, Integer cantidadDisponible, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.anioPublicacion = anioPublicacion;
        this.genero = genero;
        this.cantidadTotal = cantidadTotal;
        this.cantidadDisponible = cantidadDisponible;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public Integer getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(Integer anioPublicacion) { this.anioPublicacion = anioPublicacion; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public Integer getCantidadTotal() { return cantidadTotal; }
    public void setCantidadTotal(Integer cantidadTotal) { this.cantidadTotal = cantidadTotal; }

    public Integer getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(Integer cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String titulo;
        private String autor;
        private String isbn;
        private Integer anioPublicacion;
        private String genero;
        private Integer cantidadTotal;
        private Integer cantidadDisponible;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder titulo(String titulo) { this.titulo = titulo; return this; }
        public Builder autor(String autor) { this.autor = autor; return this; }
        public Builder isbn(String isbn) { this.isbn = isbn; return this; }
        public Builder anioPublicacion(Integer anioPublicacion) { this.anioPublicacion = anioPublicacion; return this; }
        public Builder genero(String genero) { this.genero = genero; return this; }
        public Builder cantidadTotal(Integer cantidadTotal) { this.cantidadTotal = cantidadTotal; return this; }
        public Builder cantidadDisponible(Integer cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public LibroDto build() {
            return new LibroDto(id, titulo, autor, isbn, anioPublicacion, genero, cantidadTotal, cantidadDisponible, createdAt, updatedAt);
        }
    }
}
