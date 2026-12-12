package com.EduFix.Ticket.Model;

public enum Rol {
    SOLICITANTE,
    MANTENIMIENTO,
    SUPERVISOR,
    ADMINISTRADOR;

    public static Rol desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }
        try {
            return Rol.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Rol inválido: " + valor);
        }
    }

    public boolean puedeCambiarEstado() {
        return this == MANTENIMIENTO || this == SUPERVISOR || this == ADMINISTRADOR;
    }

    public boolean puedeEliminarTicket() {
        return this == ADMINISTRADOR;
    }
}
