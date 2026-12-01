package com.EduFix.EduFix.Controller;

import com.EduFix.EduFix.Model.Usuario;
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
        return usuarioService.registrar(usuario)
                .<ResponseEntity<?>>map(nuevo -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(sinContrasena(nuevo)))
                .orElseGet(() -> ResponseEntity.badRequest()
                        .body(Map.of("error", "El RUT ya está registrado")));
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

    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listarTodos().stream()
                .map(this::sinContrasena)
                .toList();
    }

    @GetMapping("/{rut}")
    public ResponseEntity<Usuario> obtener(@PathVariable String rut) {
        return usuarioService.buscarPorRut(rut)
                .map(usuario -> ResponseEntity.ok(sinContrasena(usuario)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{rut}")
    public ResponseEntity<?> actualizar(@PathVariable String rut, @RequestBody Usuario usuario) {
        return usuarioService.actualizar(rut, usuario)
                .<ResponseEntity<?>>map(actualizado -> ResponseEntity.ok(sinContrasena(actualizado)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{rut}")
    public ResponseEntity<Void> eliminar(@PathVariable String rut) {
        if (!usuarioService.eliminar(rut)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    private Usuario sinContrasena(Usuario usuario) {
        return new Usuario(usuario.getId(), usuario.getRut(), usuario.getNombre(), "", usuario.getRol());
    }
}