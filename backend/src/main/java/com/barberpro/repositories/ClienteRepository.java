package com.barberpro.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.barberpro.entities.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    boolean existsByCorreoIgnoreCase(String correo);

    Optional<Cliente> findByUsuarioId(Integer idUsuario);

    /**
     * Busca clientes por nombre, correo o telefono.
     * Si el texto buscado es nulo o vacio, devuelve todos.
     */
    @Query("""
            SELECT c FROM Cliente c
            WHERE :texto IS NULL OR :texto = ''
               OR LOWER(c.nombreCompleto) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR LOWER(c.correo) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR c.telefono LIKE CONCAT('%', :texto, '%')
            ORDER BY c.nombreCompleto
            """)
    Page<Cliente> buscar(@Param("texto") String texto, Pageable pageable);
}
