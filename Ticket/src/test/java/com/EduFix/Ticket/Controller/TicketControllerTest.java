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
                        .header("X-Rol", "MANTENIMIENTO")
                        .content("""
                                {
                                  "estado": "Cerrado"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El estado debe ser Pendiente, En proceso o Resuelto"));
    }

    @Test
    void actualizarEstadoSinPermisoDevuelve403() throws Exception {
        mockMvc.perform(patch("/api/tickets/1/estado")
                        .contentType(APPLICATION_JSON)
                        .header("X-Rol", "SOLICITANTE")
                        .content("""
                                {
                                  "estado": "Resuelto"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Sin permisos"));
    }

    @Test
    void actualizarEstadoValidoDevuelveTicket() throws Exception {
        when(ticketService.actualizarEstado(1, "Resuelto")).thenReturn(ticketResuelto());

        mockMvc.perform(patch("/api/tickets/1/estado")
                        .contentType(APPLICATION_JSON)
                        .header("X-Rol", "MANTENIMIENTO")
                        .content("""
                                {
                                  "estado": "Resuelto"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Resuelto"));
    }

    @Test
    void eliminarSinPermisoDevuelve403() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/tickets/1")
                        .header("X-Rol", "MANTENIMIENTO"))
                .andExpect(status().isForbidden());
    }

    @Test
    void eliminarConAdminDevuelve204() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/tickets/1")
                        .header("X-Rol", "ADMINISTRADOR"))
                .andExpect(status().isNoContent());
    }

    private Ticket ticketResuelto() {
        return new Ticket(1, "Fuga de agua", "Sala 1", "Descripción", "Resuelto", null, "11-1");
    }
}
