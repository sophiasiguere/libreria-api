package com.library.biblioteca.svc;

public interface JwtSvc {

    String generateToken(String email, String rol);

    String extractEmail(String token);

    String extractRol(String token);

    boolean isTokenValid(String token);
}
