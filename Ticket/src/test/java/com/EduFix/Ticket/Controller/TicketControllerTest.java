package com.EduFix.Ticket.Controller;

import com.EduFix.Ticket.Model.Ticket;
import com.EduFix.Ticket.Service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TicketControllerTest {

    private final TicketService ticketService = mock(TicketService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new TicketController(ticketService)).build();
    }

    @Test
    void crearSinTituloDevuelve400() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "",
                                  "ubicacion": "Sala 1",
                                  "descripcion": "Descripción"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El título no puede estar vacío"));
    }

    @Test
    void crearSinUbicacionDevuelve400() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Fuga de agua",
                                  "ubicacion": "  ",
                                  "descripcion": "Descripción"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La ubicación no puede estar vacía"));
    }

    @Test
    void actualizarSinTituloDevuelve400() throws Exception {
        mockMvc.perform(put("/api/tickets/1")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "",
                                  "ubicacion": "Sala 1",
                                  "descripcion": "Descripción"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El título no puede estar vacío"));
    }

    @Test
    void actualizarEstadoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(patch("/api/tickets/1/estado")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "estado": "En proceso"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El estado debe ser Pendiente o Resuelto"));
    }

    @Test
    void actualizarEstadoValidoDevuelveTicket() throws Exception {
        when(ticketService.actualizarEstado(1, "Resuelto")).thenReturn(ticketResuelto());

        mockMvc.perform(patch("/api/tickets/1/estado")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "estado": "Resuelto"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Resuelto"));
    }

    private Ticket ticketResuelto() {
        return new Ticket(1, "Fuga de agua", "Sala 1", "Descripción", "Resuelto", null);
    }
}
