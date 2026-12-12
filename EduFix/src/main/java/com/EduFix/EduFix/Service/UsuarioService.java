package com.EduFix.EduFix.Service;

import com.EduFix.EduFix.Model.Rol;
import com.EduFix.EduFix.Model.Usuario;
import com.EduFix.EduFix.Repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Usuario> registrar(Usuario usuario) {
        if (usuarioRepository.existsByRut(usuario.getRut())) {
            return Optional.empty();
        }
        usuario.setRol(Rol.SOLICITANTE.name());
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        return Optional.of(usuarioRepository.save(usuario));
    }

    public Optional<Usuario> login(String rut, String contrasenaPlana) {
        return usuarioRepository.findByRut(rut)
                .filter(u -> passwordEncoder.matches(contrasenaPlana, u.getContrasena()));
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
}