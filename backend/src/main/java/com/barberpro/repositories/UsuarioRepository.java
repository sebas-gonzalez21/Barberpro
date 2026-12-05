package com.barberpro.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barberpro.entities.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
