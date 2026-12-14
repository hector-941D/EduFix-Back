package com.EduFix.EduFix.Service;

import com.EduFix.EduFix.Model.Rol;
import com.EduFix.EduFix.Model.Usuario;
import com.EduFix.EduFix.Repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private static final String CARACTERES_TEMPORAL =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Usuario> registrar(Usuario usuario) {
        if (usuarioRepository.existsByRut(usuario.getRut())) {
            return Optional.empty();
        }
        usuario.setRol(Rol.SOLICITANTE.name());
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        usuario.setDebeCambiarContrasena(false);
        return Optional.of(usuarioRepository.save(usuario));
    }

    public Optional<Usuario> login(String rut, String contrasenaPlana) {
        return usuarioRepository.findByRut(rut)
                .filter(u -> passwordEncoder.matches(contrasenaPlana, u.getContrasena()));
    }

    // Genera una clave temporal, la guarda hasheada y obliga a cambiarla al entrar.
    public Optional<String> recuperarContrasena(String rut) {
        return usuarioRepository.findByRut(rut).map(usuario -> {
            String temporal = generarContrasenaTemporal();
            usuario.setContrasena(passwordEncoder.encode(temporal));
            usuario.setDebeCambiarContrasena(true);
            usuarioRepository.save(usuario);
            return temporal;
        });
    }

    // Cambia la clave verificando la actual. Lanza excepción si la actual no coincide.
    public Optional<Usuario> cambiarContrasena(String rut, String contrasenaActual, String contrasenaNueva) {
        if (contrasenaNueva == null || contrasenaNueva.length() < 8) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 8 caracteres");
        }
        return usuarioRepository.findByRut(rut).map(usuario -> {
            if (contrasenaActual == null || !passwordEncoder.matches(contrasenaActual, usuario.getContrasena())) {
                throw new ContrasenaIncorrectaException("La contraseña actual no coincide");
            }
            usuario.setContrasena(passwordEncoder.encode(contrasenaNueva));
            usuario.setDebeCambiarContrasena(false);
            return usuarioRepository.save(usuario);
        });
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorRut(String rut) {
        return usuarioRepository.findByRut(rut);
    }

    public Optional<Usuario> actualizar(String rut, Usuario datos) {
        return usuarioRepository.findByRut(rut).map(existente -> {
            existente.setNombre(datos.getNombre());
            if (datos.getRol() != null && !datos.getRol().isBlank()) {
                Rol rolValidado = Rol.desdeTexto(datos.getRol());
                existente.setRol(rolValidado.name());
            }
            if (datos.getContrasena() != null && !datos.getContrasena().isBlank()) {
                existente.setContrasena(passwordEncoder.encode(datos.getContrasena()));
            }
            return usuarioRepository.save(existente);
        });
    }

    public Optional<Usuario> cambiarRol(String rut, String nuevoRol) {
        Rol rolValidado = Rol.desdeTexto(nuevoRol);
        return usuarioRepository.findByRut(rut).map(existente -> {
            existente.setRol(rolValidado.name());
            return usuarioRepository.save(existente);
        });
    }

    public boolean eliminar(String rut) {
        return usuarioRepository.findByRut(rut)
                .map(usuario -> {
                    usuarioRepository.delete(usuario);
                    return true;
                })
                .orElse(false);
    }

    // 10 caracteres al azar, combinando letras y números.
    private String generarContrasenaTemporal() {
        StringBuilder temporal = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            temporal.append(CARACTERES_TEMPORAL.charAt(random.nextInt(CARACTERES_TEMPORAL.length())));
        }
        return temporal.toString();
    }
}