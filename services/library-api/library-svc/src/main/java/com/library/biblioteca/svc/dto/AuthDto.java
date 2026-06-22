package com.library.biblioteca.svc.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDto {

    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
    private String password;

    private String token;
    private String tipo;
    private String rol;

    public AuthDto() {}

    public AuthDto(String nombre, String email, String password, String token, String tipo, String rol) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.token = token;
        this.tipo = tipo;
        this.rol = rol;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String nombre;
        private String email;
        private String password;
        private String token;
        private String tipo;
        private String rol;

        public Builder nombre(String nombre) { this.nombre = nombre; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder password(String password) { this.password = password; return this; }
        public Builder token(String token) { this.token = token; return this; }
        public Builder tipo(String tipo) { this.tipo = tipo; return this; }
        public Builder rol(String rol) { this.rol = rol; return this; }

        public AuthDto build() {
            return new AuthDto(nombre, email, password, token, tipo, rol);
        }
    }
}
