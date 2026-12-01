package com.EduFix.EduFix.Repository;

import com.EduFix.EduFix.Model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByRut(String rut);
    boolean existsByRut(String rut);
}