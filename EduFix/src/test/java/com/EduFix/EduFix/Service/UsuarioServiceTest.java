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
import static org.junit.jupiter.api.Assertions.assertFalse;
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
        Usuario usuario = new Usuario(null, "12345678-9", "Ana", "secreta", "SOLICITANTE", false);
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
        Usuario usuario = new Usuario(null, "12345678-9", "Ana", "secreta", "ADMINISTRADOR", false);
        when(usuarioRepository.existsByRut(usuario.getRut())).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Usuario> resultado = usuarioService.registrar(usuario);

        assertTrue(resultado.isPresent());
        assertEquals("SOLICITANTE", resultado.get().getRol());
    }

    @Test
    void registrarRutDuplicadoNoGuardaUsuario() {
        Usuario usuario = new Usuario(null, "12345678-9", "Ana", "secreta", "SOLICITANTE", false);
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
        Usuario existente = new Usuario(1, "12345678-9", "Ana", passwordEncoder.encode("secreta"), "SOLICITANTE", false);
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
        Usuario existente = new Usuario(1, "12345678-9", "Ana", passwordEncoder.encode("secreta"), "SOLICITANTE", false);
        when(usuarioRepository.findByRut("12345678-9")).thenReturn(Optional.of(existente));

        Usuario datos = new Usuario(null, "12345678-9", "Ana", "", "ROL_FALSO", false);

        assertThrows(IllegalArgumentException.class, () -> usuarioService.actualizar("12345678-9", datos));
    }

    @Test
    void recuperarContrasenaConRutInexistenteDevuelveVacio() {
        when(usuarioRepository.findByRut("no-existe")).thenReturn(Optional.empty());

        Optional<String> resultado = usuarioService.recuperarContrasena("no-existe");

        assertTrue(resultado.isEmpty());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void recuperarContrasenaGeneraClaveTemporalHasheadaYPideCambio() {
        Usuario existente = usuarioConContrasena("secreta");
        when(usuarioRepository.findByRut(existente.getRut())).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<String> resultado = usuarioService.recuperarContrasena(existente.getRut());

        assertTrue(resultado.isPresent());
        assertEquals(10, resultado.get().length());
        assertNotEquals(resultado.get(), existente.getContrasena());
        assertTrue(passwordEncoder.matches(resultado.get(), existente.getContrasena()));
        assertTrue(existente.getDebeCambiarContrasena());
        verify(usuarioRepository).save(existente);
    }

    @Test
    void cambiarContrasenaConClaveActualIncorrectaLanzaExcepcion() {
        Usuario existente = usuarioConContrasena("secreta");
        when(usuarioRepository.findByRut(existente.getRut())).thenReturn(Optional.of(existente));

        assertThrows(ContrasenaIncorrectaException.class,
                () -> usuarioService.cambiarContrasena(existente.getRut(), "incorrecta", "nuevaClave1"));

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void cambiarContrasenaExitosaGuardaHashYLimpiaBandera() {
        Usuario existente = usuarioConContrasena("secreta");
        existente.setDebeCambiarContrasena(true);
        when(usuarioRepository.findByRut(existente.getRut())).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Usuario> resultado = usuarioService.cambiarContrasena(existente.getRut(), "secreta", "nuevaClave1");

        assertTrue(resultado.isPresent());
        assertFalse(resultado.get().getDebeCambiarContrasena());
        assertTrue(passwordEncoder.matches("nuevaClave1", resultado.get().getContrasena()));
    }

    @Test
    void cambiarContrasenaCortaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.cambiarContrasena("12345678-9", "secreta", "corta"));

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    private Usuario usuarioConContrasena(String contrasena) {
        return new Usuario(
                1,
                "12345678-9",
                "Ana",
                passwordEncoder.encode(contrasena),
                "SOLICITANTE",
                false
        );
    }
}
