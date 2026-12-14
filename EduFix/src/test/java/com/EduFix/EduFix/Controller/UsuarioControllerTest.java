package com.EduFix.EduFix.Controller;

import com.EduFix.EduFix.Model.Usuario;
import com.EduFix.EduFix.Service.ContrasenaIncorrectaException;
import com.EduFix.EduFix.Service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class UsuarioControllerTest {

    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new UsuarioController(usuarioService)).build();
    }

    @Test
    void registrarDevuelveUsuarioSinContrasena() throws Exception {
        when(usuarioService.registrar(any(Usuario.class))).thenReturn(Optional.of(usuario()));

        mockMvc.perform(post("/api/usuarios")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "rut": "12345678-9",
                                  "nombre": "Ana",
                                  "contrasena": "secreta",
                                  "rol": "ADMINISTRADOR"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rut").value("12345678-9"))
                .andExpect(jsonPath("$.contrasena").value(""));
    }

    @Test
    void registrarRutDuplicadoDevuelve400ConError() throws Exception {
        when(usuarioService.registrar(any(Usuario.class))).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/usuarios")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "rut": "12345678-9",
                                  "nombre": "Ana",
                                  "contrasena": "secreta",
                                  "rol": "alumno"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El RUT ya está registrado"));
    }

    @Test
    void loginDevuelveUsuarioSinContrasena() throws Exception {
        when(usuarioService.login("12345678-9", "secreta")).thenReturn(Optional.of(usuario()));

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "rut": "12345678-9",
                                  "contrasena": "secreta"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contrasena").value(""))
                .andExpect(jsonPath("$.debeCambiarContrasena").value(false));
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        when(usuarioService.login("12345678-9", "incorrecta")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "rut": "12345678-9",
                                  "contrasena": "incorrecta"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarSinRolAdminDevuelve403() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                        .header("X-Rol", "SOLICITANTE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Sin permisos"));
    }

    @Test
    void listarConRolAdminDevuelve200() throws Exception {
        when(usuarioService.listarTodos()).thenReturn(java.util.List.of(usuario()));

        mockMvc.perform(get("/api/usuarios")
                        .header("X-Rol", "ADMINISTRADOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contrasena").value(""));
    }

    @Test
    void cambiarRolSinPermisoDevuelve403() throws Exception {
        mockMvc.perform(put("/api/usuarios/12345678-9/rol")
                        .contentType(APPLICATION_JSON)
                        .header("X-Rol", "SOLICITANTE")
                        .content("""
                                { "rol": "SUPERVISOR" }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void cambiarRolConAdminDevuelve200() throws Exception {
        Usuario actualizado = new Usuario(1, "12345678-9", "Ana", "$2a$hash", "SUPERVISOR", false);
        when(usuarioService.cambiarRol("12345678-9", "SUPERVISOR")).thenReturn(Optional.of(actualizado));

        mockMvc.perform(put("/api/usuarios/12345678-9/rol")
                        .contentType(APPLICATION_JSON)
                        .header("X-Rol", "ADMINISTRADOR")
                        .content("""
                                { "rol": "SUPERVISOR" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("SUPERVISOR"))
                .andExpect(jsonPath("$.contrasena").value(""));
    }

    @Test
    void cambiarRolInvalidoDevuelve400() throws Exception {
        when(usuarioService.cambiarRol("12345678-9", "NOPE")).thenThrow(new IllegalArgumentException("Rol inválido: NOPE"));

        mockMvc.perform(put("/api/usuarios/12345678-9/rol")
                        .contentType(APPLICATION_JSON)
                        .header("X-Rol", "ADMINISTRADOR")
                        .content("""
                                { "rol": "NOPE" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Rol inválido: NOPE"));
    }

    @Test
    void obtenerPorRutDevuelveUsuarioSinContrasena() throws Exception {
        when(usuarioService.buscarPorRut("12345678-9")).thenReturn(Optional.of(usuario()));

        mockMvc.perform(get("/api/usuarios/12345678-9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rut").value("12345678-9"))
                .andExpect(jsonPath("$.contrasena").value(""));
    }

    @Test
    void obtenerPorRutDevuelve404SiNoExiste() throws Exception {
        when(usuarioService.buscarPorRut("no-existe")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/no-existe"))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizarPorRutDevuelveUsuarioSinContrasena() throws Exception {
        when(usuarioService.actualizar(eq("12345678-9"), any(Usuario.class)))
                .thenReturn(Optional.of(usuario()));

        mockMvc.perform(put("/api/usuarios/12345678-9")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "rut": "12345678-9",
                                  "nombre": "Ana",
                                  "contrasena": "",
                                  "rol": "alumno"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contrasena").value(""));
    }

    @Test
    void actualizarPorRutDevuelve404SiNoExiste() throws Exception {
        when(usuarioService.actualizar(eq("no-existe"), any(Usuario.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/usuarios/no-existe")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "rut": "no-existe",
                                  "nombre": "Ana",
                                  "contrasena": "",
                                  "rol": "alumno"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarPorRutDevuelve204SiExiste() throws Exception {
        when(usuarioService.eliminar("12345678-9")).thenReturn(true);

        mockMvc.perform(delete("/api/usuarios/12345678-9"))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminarPorRutDevuelve404SiNoExiste() throws Exception {
        when(usuarioService.eliminar("no-existe")).thenReturn(false);

        mockMvc.perform(delete("/api/usuarios/no-existe"))
                .andExpect(status().isNotFound());
    }

    @Test
    void recuperarContrasenaDevuelveClaveTemporal() throws Exception {
        when(usuarioService.recuperarContrasena("12345678-9")).thenReturn(Optional.of("Abc123XyZ9"));

        mockMvc.perform(post("/api/usuarios/recuperar")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                { "rut": "12345678-9" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contrasenaTemporal").value("Abc123XyZ9"));
    }

    @Test
    void recuperarContrasenaConRutInexistenteDevuelve404() throws Exception {
        when(usuarioService.recuperarContrasena("no-existe")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/usuarios/recuperar")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                { "rut": "no-existe" }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe un usuario con ese RUT"));
    }

    @Test
    void cambiarContrasenaConClaveActualIncorrectaDevuelve401() throws Exception {
        when(usuarioService.cambiarContrasena("12345678-9", "mala", "nuevaClave1"))
                .thenThrow(new ContrasenaIncorrectaException("La contraseña actual no coincide"));

        mockMvc.perform(put("/api/usuarios/12345678-9/contrasena")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "contrasenaActual": "mala",
                                  "contrasenaNueva": "nuevaClave1"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("La contraseña actual no coincide"));
    }

    @Test
    void cambiarContrasenaExitosaDevuelve200() throws Exception {
        Usuario actualizado = new Usuario(1, "12345678-9", "Ana", "$2a$hash", "SOLICITANTE", false);
        when(usuarioService.cambiarContrasena("12345678-9", "secreta", "nuevaClave1"))
                .thenReturn(Optional.of(actualizado));

        mockMvc.perform(put("/api/usuarios/12345678-9/contrasena")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "contrasenaActual": "secreta",
                                  "contrasenaNueva": "nuevaClave1"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contrasena").value(""))
                .andExpect(jsonPath("$.debeCambiarContrasena").value(false));
    }

    @Test
    void cambiarContrasenaCortaDevuelve400() throws Exception {
        when(usuarioService.cambiarContrasena("12345678-9", "secreta", "corta"))
                .thenThrow(new IllegalArgumentException("La nueva contraseña debe tener al menos 8 caracteres"));

        mockMvc.perform(put("/api/usuarios/12345678-9/contrasena")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "contrasenaActual": "secreta",
                                  "contrasenaNueva": "corta"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La nueva contraseña debe tener al menos 8 caracteres"));
    }

    private Usuario usuario() {
        return new Usuario(1, "12345678-9", "Ana", "$2a$hash", "SOLICITANTE", false);
    }
}
