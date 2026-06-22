package com.library.biblioteca.svc.exceptions;

public class UsuarioException extends BaseServiceException {

    public UsuarioException(String mensaje) {
        super(mensaje);
    }

    public static class NotFoundException extends BaseServiceException.NotFoundException {
        public NotFoundException(String mensaje) {
            super(mensaje);
        }
    }

    public static class DuplicateException extends BaseServiceException.DuplicateException {
        public DuplicateException(String mensaje) {
            super(mensaje);
        }
    }
}
