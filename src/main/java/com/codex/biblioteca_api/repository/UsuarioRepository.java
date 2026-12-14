package com.codex.biblioteca_api.repository;

import com.codex.biblioteca_api.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    List<Usuario> findByActivoTrue();

    long countByActivo(Boolean activo);

    long countByRolAndActivoTrue(com.codex.biblioteca_api.model.RolUsuario rol);

    List<Usuario> findByActivo(Boolean activo);
}
