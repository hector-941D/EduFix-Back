package com.EduFix.Ticket.Controller;

import com.EduFix.Ticket.Model.Rol;
import com.EduFix.Ticket.Model.Ticket;
import com.EduFix.Ticket.Service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Ticket ticket) {
        String error = validarTicket(ticket);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.crear(ticket));
    }

    @GetMapping
    public List<Ticket> listar(@RequestParam(value = "creadoPor", required = false) String creadoPor) {
        return ticketService.listar(creadoPor);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> obtener(@PathVariable Integer id) {
        return ticketService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Ticket ticket) {
        String error = validarTicket(ticket);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));
        }
        try {
            return ResponseEntity.ok(ticketService.actualizar(id, ticket));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Rol", required = false) String rolHeader) {
        Rol rol = obtenerRol(rolHeader);
        if (rol == null || !rol.puedeCambiarEstado()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Sin permisos"));
        }

        String estado = body.get("estado");
        if (!"Pendiente".equals(estado) && !"En proceso".equals(estado) && !"Resuelto".equals(estado)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El estado debe ser Pendiente, En proceso o Resuelto"));
        }
        try {
            return ResponseEntity.ok(ticketService.actualizarEstado(id, estado));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Rol", required = false) String rolHeader) {
        Rol rol = obtenerRol(rolHeader);
        if (rol == null || !rol.puedeEliminarTicket()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Sin permisos"));
        }
        ticketService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private Rol obtenerRol(String rolHeader) {
        if (rolHeader == null) return null;
        try {
            return Rol.desdeTexto(rolHeader);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String validarTicket(Ticket ticket) {
        if (ticket.getTitulo() == null || ticket.getTitulo().isBlank()) {
            return "El título no puede estar vacío";
        }
        if (ticket.getUbicacion() == null || ticket.getUbicacion().isBlank()) {
            return "La ubicación no puede estar vacía";
        }
        return null;
    }
}