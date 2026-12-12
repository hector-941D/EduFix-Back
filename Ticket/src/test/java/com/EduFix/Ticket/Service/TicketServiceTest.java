package com.EduFix.Ticket.Service;

import com.EduFix.Ticket.Model.Ticket;
import com.EduFix.Ticket.Repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void crearConEstadoNuloUsaPendientePorDefecto() {
        Ticket ticket = new Ticket(null, "Fuga de agua", "Sala 1", "Descripción", null, null, "11-1");
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Ticket resultado = ticketService.crear(ticket);

        assertEquals("Pendiente", resultado.getEstado());
        assertEquals("11-1", resultado.getCreadoPor());
    }

    @Test
    void crearConEstadoVacioUsaPendientePorDefecto() {
        Ticket ticket = new Ticket(null, "Fuga de agua", "Sala 1", "Descripción", " ", null, "11-1");
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Ticket resultado = ticketService.crear(ticket);

        assertEquals("Pendiente", resultado.getEstado());
    }

    @Test
    void actualizarEstadoGuardaElNuevoEstado() {
        Ticket existente = new Ticket(7, "Fuga de agua", "Sala 1", "Descripción", "Pendiente", null, "11-1");
        when(ticketRepository.findById(7)).thenReturn(Optional.of(existente));
        when(ticketRepository.save(existente)).thenReturn(existente);

        Ticket resultado = ticketService.actualizarEstado(7, "Resuelto");

        assertEquals("Resuelto", resultado.getEstado());
    }

    @Test
    void listarFiltraPorCreadoPorCuandoSeEntregaRut() {
        when(ticketRepository.findAllByCreadoPorOrderByIdDesc("11-1"))
                .thenReturn(java.util.List.of(new Ticket(1, "T", "S1", "D", "Pendiente", null, "11-1")));

        var resultado = ticketService.listar("11-1");

        assertEquals(1, resultado.size());
        assertEquals("11-1", resultado.get(0).getCreadoPor());
    }
}
