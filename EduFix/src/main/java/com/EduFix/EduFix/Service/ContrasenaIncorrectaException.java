package com.EduFix.EduFix.Service;

public class ContrasenaIncorrectaException extends RuntimeException {

    public ContrasenaIncorrectaException(String mensaje) {
        super(mensaje);
    }
}
