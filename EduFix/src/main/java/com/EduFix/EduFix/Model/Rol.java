package com.EduFix.EduFix.Model;

public enum Rol {
    SOLICITANTE {
        @Override public boolean puedeCrearTicket() { return true; }
        @Override public boolean puedeVerTodosLosTickets() { return false; }
        @Override public boolean puedeCambiarEstado() { return false; }
        @Override public boolean puedeEliminarTicket() { return false; }
        @Override public boolean puedeGestionarUsuarios() { return false; }
    },
    MANTENIMIENTO {
        @Override public boolean puedeCrearTicket() { return false; }
        @Override public boolean puedeVerTodosLosTickets() { return true; }
        @Override public boolean puedeCambiarEstado() { return true; }
        @Override public boolean puedeEliminarTicket() { return false; }
        @Override public boolean puedeGestionarUsuarios() { return false; }
    },
    SUPERVISOR {
        @Override public boolean puedeCrearTicket() { return false; }
        @Override public boolean puedeVerTodosLosTickets() { return true; }
        @Override public boolean puedeCambiarEstado() { return true; }
        @Override public boolean puedeEliminarTicket() { return false; }
        @Override public boolean puedeGestionarUsuarios() { return false; }
    },
    ADMINISTRADOR {
        @Override public boolean puedeCrearTicket() { return true; }
        @Override public boolean puedeVerTodosLosTickets() { return true; }
        @Override public boolean puedeCambiarEstado() { return true; }
        @Override public boolean puedeEliminarTicket() { return true; }
        @Override public boolean puedeGestionarUsuarios() { return true; }
    };

    public abstract boolean puedeCrearTicket();
    public abstract boolean puedeVerTodosLosTickets();
    public abstract boolean puedeCambiarEstado();
    public abstract boolean puedeEliminarTicket();
    public abstract boolean puedeGestionarUsuarios();

    // Valida el texto recibido. Lanza excepción si el rol no existe (manejo de error).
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
}
