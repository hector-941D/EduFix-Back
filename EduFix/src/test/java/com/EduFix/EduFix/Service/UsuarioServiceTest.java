package com.EduFix.EduFix.Service;

import com.EduFix.EduFix.Model.Usuario;
import com.EduFix.EduFix.Repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void registrarGuardaLaContrasenaConBCrypt() {
        Usuario usuario = new Usuario(null, "12345678-9", "Ana", "secreta", "SOLICITANTE");
        when(usuarioRepository.existsByRut(usuario.getRut())).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Usuario> resultado = usuarioService.registrar(usuario);

        assertTrue(resultado.isPresent());
        String contrasenaGuardada = resultado.get().getContrasena();
        assertNotEquals("secreta", contrasenaGuardada);
        assertTrue(passwordEncoder.matches("secreta", contrasenaGuardada));
    }

    @Test
    void registrarFuerzaRolSolicitanteAunqueEnvienOtro() {
        Usuario usuario = new Usuario(null, "12345678-9", "Ana", "secreta", "ADMINISTRADOR");
        when(usuarioRepository.existsByRut(usuario.getRut())).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Usuario> resultado = usuarioService.registrar(usuario);

        assertTrue(resultado.isPresent());
        assertEquals("SOLICITANTE", resultado.get().getRol());
    }

    @Test
    void registrarRutDuplicadoNoGuardaUsuario() {
        Usuario usuario = new Usuario(null, "12345678-9", "Ana", "secreta", "SOLICITANTE");
        when(usuarioRepository.existsByRut(usuario.getRut())).thenReturn(true);

        Optional<Usuario> resultado = usuarioService.registrar(usuario);

        assertTrue(resultado.isEmpty());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void loginAceptaContrasenaCorrecta() {
        Usuario usuario = usuarioConContrasena("secreta");
        when(usuarioRepository.findByRut(usuario.getRut())).thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado = usuarioService.login(usuario.getRut(), "secreta");

        assertTrue(resultado.isPresent());
    }

    @Test
    void loginRechazaContrasenaIncorrecta() {
        Usuario usuario = usuarioConContrasena("secreta");
        when(usuarioRepository.findByRut(usuario.getRut())).thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado = usuarioService.login(usuario.getRut(), "incorrecta");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void cambiarRolActualizaCuandoRolEsValido() {
        Usuario existente = new Usuario(1, "12345678-9", "Ana", passwordEncoder.encode("secreta"), "SOLICITANTE");
        when(usuarioRepository.findByRut("12345678-9")).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Usuario> resultado = usuarioService.cambiarRol("12345678-9", "SUPERVISOR");

        assertTrue(resultado.isPresent());
        assertEquals("SUPERVISOR", resultado.get().getRol());
    }

    @Test
    void cambiarRolLanzaExcepcionSiRolEsInvalido() {
        assertThrows(IllegalArgumentException.class, () -> usuarioService.cambiarRol("12345678-9", "NO_EXISTE"));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void actualizarConRolInvalidoLanzaExcepcion() {
        Usuario existente = new Usuario(1, "12345678-9", "Ana", passwordEncoder.encode("secreta"), "SOLICITANTE");
        when(usuarioRepository.findByRut("12345678-9")).thenReturn(Optional.of(existente));

        Usuario datos = new Usuario(null, "12345678-9", "Ana", "", "ROL_FALSO");

        assertThrows(IllegalArgumentException.class, () -> usuarioService.actualizar("12345678-9", datos));
    }

    private Usuario usuarioConContrasena(String contrasena) {
        return new Usuario(
                1,
                "12345678-9",
                "Ana",
                passwordEncoder.encode(contrasena),
                "SOLICITANTE"
        );
    }
}
