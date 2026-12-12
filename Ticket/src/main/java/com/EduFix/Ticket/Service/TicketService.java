package com.EduFix.Ticket.Service;

import com.EduFix.Ticket.Model.Ticket;
import com.EduFix.Ticket.Repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public Ticket crear(Ticket ticket) {
        if (ticket.getEstado() == null || ticket.getEstado().isBlank()) {
            ticket.setEstado("Pendiente");
        }
        return ticketRepository.save(ticket);
    }

    public List<Ticket> listar(String creadoPor) {
        if (creadoPor != null && !creadoPor.isBlank()) {
            return ticketRepository.findAllByCreadoPorOrderByIdDesc(creadoPor);
        }
        return ticketRepository.findAllByOrderByIdDesc();
    }

    public Optional<Ticket> buscarPorId(Integer id) {
        return ticketRepository.findById(id);
    }

    public Ticket actualizar(Integer id, Ticket datos) {
        Ticket existente = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        existente.setTitulo(datos.getTitulo());
        existente.setUbicacion(datos.getUbicacion());
        existente.setDescripcion(datos.getDescripcion());
        existente.setEstado(datos.getEstado());
        existente.setImagenUri(datos.getImagenUri());
        return ticketRepository.save(existente);
    }

    public Ticket actualizarEstado(Integer id, String nuevoEstado) {
        Ticket existente = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));
        existente.setEstado(nuevoEstado);
        return ticketRepository.save(existente);
    }

    public void eliminar(Integer id) {
        ticketRepository.deleteById(id);
    }
}