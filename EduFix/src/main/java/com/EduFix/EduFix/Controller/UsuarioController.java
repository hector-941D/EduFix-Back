package com.EduFix.EduFix.Controller;

import com.EduFix.EduFix.Model.Rol;
import com.EduFix.EduFix.Model.Usuario;
import com.EduFix.EduFix.Service.ContrasenaIncorrectaException;
import com.EduFix.EduFix.Service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Usuario usuario) {
        try {
            return usuarioService.registrar(usuario)
                    .<ResponseEntity<?>>map(nuevo -> ResponseEntity.status(HttpStatus.CREATED)
                            .body(sinContrasena(nuevo)))
                    .orElseGet(() -> ResponseEntity.badRequest()
                            .body(Map.of("error", "El RUT ya está registrado")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String rut = credenciales.get("rut");
        String contrasena = credenciales.get("contrasena");

        return usuarioService.login(rut, contrasena)
                .<ResponseEntity<?>>map(usuario -> ResponseEntity.ok(sinContrasena(usuario)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Credenciales inválidas")));
    }

    @PostMapping("/recuperar")
    public ResponseEntity<?> recuperarContrasena(@RequestBody Map<String, String> body) {
        return usuarioService.recuperarContrasena(body.get("rut"))
                .<ResponseEntity<?>>map(temporal -> ResponseEntity.ok(Map.of("contrasenaTemporal", temporal)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No existe un usuario con ese RUT")));
    }

    @PutMapping("/{rut}/contrasena")
    public ResponseEntity<?> cambiarContrasena(
            @PathVariable String rut,
            @RequestBody Map<String, String> body) {
        try {
            return usuarioService.cambiarContrasena(rut, body.get("contrasenaActual"), body.get("contrasenaNueva"))
                    .<ResponseEntity<?>>map(actualizado -> ResponseEntity.ok(sinContrasena(actualizado)))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (ContrasenaIncorrectaException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listar(@RequestHeader(value = "X-Rol", required = false) String rolHeader) {
        if (!esAdmin(rolHeader)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Sin permisos"));
        }
        List<Usuario> usuarios = usuarioService.listarTodos().stream()
                .map(this::sinContrasena)
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{rut}")
    public ResponseEntity<Usuario> obtener(@PathVariable String rut) {
        return usuarioService.buscarPorRut(rut)
                .map(usuario -> ResponseEntity.ok(sinContrasena(usuario)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{rut}")
    public ResponseEntity<?> actualizar(@PathVariable String rut, @RequestBody Usuario usuario) {
        try {
            return usuarioService.actualizar(rut, usuario)
                    .<ResponseEntity<?>>map(actualizado -> ResponseEntity.ok(sinContrasena(actualizado)))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{rut}/rol")
    public ResponseEntity<?> cambiarRol(
            @PathVariable String rut,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Rol", required = false) String rolHeader) {
        if (!esAdmin(rolHeader)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Sin permisos"));
        }
        try {
            return usuarioService.cambiarRol(rut, body.get("rol"))
                    .<ResponseEntity<?>>map(actualizado -> ResponseEntity.ok(sinContrasena(actualizado)))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{rut}")
    public ResponseEntity<Void> eliminar(@PathVariable String rut) {
        if (!usuarioService.eliminar(rut)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    private boolean esAdmin(String rolHeader) {
        if (rolHeader == null) return false;
        try {
            return Rol.desdeTexto(rolHeader) == Rol.ADMINISTRADOR;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private Usuario sinContrasena(Usuario usuario) {
        return new Usuario(
                usuario.getId(),
                usuario.getRut(),
                usuario.getNombre(),
                "",
                usuario.getRol(),
                Boolean.TRUE.equals(usuario.getDebeCambiarContrasena())
        );
    }
}