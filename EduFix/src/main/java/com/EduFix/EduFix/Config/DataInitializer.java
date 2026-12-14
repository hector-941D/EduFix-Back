package com.EduFix.EduFix.Config;

import com.EduFix.EduFix.Model.Rol;
import com.EduFix.EduFix.Model.Usuario;
import com.EduFix.EduFix.Repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin(UsuarioRepository usuarioRepository) {
        return args -> {
            String rutAdmin = "admin@edufix";
            if (!usuarioRepository.existsByRut(rutAdmin)) {
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                Usuario admin = new Usuario(
                        null,
                        rutAdmin,
                        "Administrador EduFix",
                        encoder.encode("Admin123"),
                        Rol.ADMINISTRADOR.name(),
                        false
                );
                usuarioRepository.save(admin);
            }
        };
    }
}
