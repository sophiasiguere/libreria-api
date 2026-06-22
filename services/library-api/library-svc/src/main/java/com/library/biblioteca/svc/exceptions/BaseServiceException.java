package com.library.biblioteca.svc.exceptions;

public abstract class BaseServiceException extends RuntimeException {

    public BaseServiceException(String mensaje) {
        super(mensaje);
    }

    public static abstract class NotFoundException extends BaseServiceException {
        public NotFoundException(String mensaje) {
            super(mensaje);
        }
    }

    public static abstract class DuplicateException extends BaseServiceException {
        public DuplicateException(String mensaje) {
            super(mensaje);
        }
    }

}
